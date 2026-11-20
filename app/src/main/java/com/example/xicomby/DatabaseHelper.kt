package com.example.xicomby

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Locale
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

internal class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, "xicomby.db", null, 2) {
    override fun onConfigure(db: SQLiteDatabase) {
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE accounts (
                id INTEGER PRIMARY KEY, name TEXT NOT NULL, email TEXT NOT NULL,
                role TEXT NOT NULL, password TEXT NOT NULL, recovery TEXT NOT NULL,
                surnames TEXT NOT NULL DEFAULT '',
                address TEXT NOT NULL DEFAULT '', phone TEXT NOT NULL DEFAULT '',
                UNIQUE(email, role)
            )
        """.trimIndent())
        db.execSQL("""
            CREATE TABLE routes (
                code TEXT PRIMARY KEY, title TEXT NOT NULL, frequency TEXT NOT NULL,
                first_departure TEXT NOT NULL, last_departure TEXT NOT NULL,
                stops TEXT NOT NULL, active INTEGER NOT NULL
            )
        """.trimIndent())
        db.execSQL("""
            CREATE TABLE favorites (
                account_id INTEGER REFERENCES accounts(id) ON DELETE CASCADE,
                route_code TEXT REFERENCES routes(code) ON DELETE CASCADE,
                PRIMARY KEY(account_id, route_code)
            )
        """.trimIndent())
        val routes = listOf(
            TransitRoute("R-05", "Centro ⇄ La Esperanza", "8", "05:30", "22:30",
                listOf("Centro", "Terminal de Autobuses", "Calle Allende", "La Esperanza")),
            TransitRoute("R-14", "Centro ⇄ San Isidro", "12", "06:00", "21:45",
                listOf("Centro", "San Isidro")),
            TransitRoute("R-02", "Cecyte", stops = listOf("Cecyte")),
            TransitRoute("R-08", "Tabacal", stops = listOf("Tabacal"))
        )
        routes.forEach { db.insertOrThrow("routes", null, it.values()) }
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE accounts ADD COLUMN surnames TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE accounts ADD COLUMN address TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE accounts ADD COLUMN phone TEXT NOT NULL DEFAULT ''")
        }
    }

    fun register(profile: Perfil, role: Role, password: String, recovery: String): Boolean {
        val values = profile.values().apply {
            put("role", role.name)
            put("password", hash(password))
            put("recovery", hash(recovery))
        }
        return writableDatabase.insertWithOnConflict("accounts", null, values, SQLiteDatabase.CONFLICT_IGNORE) != -1L
    }

    fun account(id: Long): Account? = readableDatabase.rawQuery(
        "SELECT id, role, name, surnames, address, phone, email FROM accounts WHERE id=?",
        arrayOf(id.toString())
    ).use { cursor ->
        if (!cursor.moveToFirst()) return null
        val profile = Perfil(cursor.getString(2), cursor.getString(3), cursor.getString(4),
            cursor.getString(5), cursor.getString(6))
        Account(cursor.getLong(0), Role.valueOf(cursor.getString(1)), profile)
    }

    fun updateProfile(accountId: Long, profile: Perfil): Boolean =
        writableDatabase.updateWithOnConflict(
            "accounts", profile.values(), "id=?", arrayOf(accountId.toString()), SQLiteDatabase.CONFLICT_IGNORE
        ) == 1

    private fun Perfil.values() = ContentValues().apply {
        put("name", nombre.trim())
        put("surnames", apellidos.trim())
        put("address", direccion.trim())
        put("phone", telefono.trim())
        put("email", correo.trim().lowercase(Locale.ROOT))
    }

    fun login(email: String, role: Role, password: String): Account? {
        val credentials = credential(email, role, recovery = false) ?: return null
        return if (matches(password, credentials.second)) account(credentials.first) else null
    }

    fun resetPassword(email: String, role: Role, recovery: String, newPassword: String): Boolean {
        val credentials = credential(email, role, recovery = true) ?: return false
        if (!matches(recovery, credentials.second)) return false
        return writableDatabase.update("accounts", ContentValues().apply { put("password", hash(newPassword)) },
            "id=?", arrayOf(credentials.first.toString())) == 1
    }

    private fun credential(email: String, role: Role, recovery: Boolean): Pair<Long, String>? {
        val column = if (recovery) "recovery" else "password"
        return readableDatabase.rawQuery("SELECT id, $column FROM accounts WHERE email=? AND role=?",
            arrayOf(email.trim().lowercase(Locale.ROOT), role.name)).use {
            if (it.moveToFirst()) it.getLong(0) to it.getString(1) else null
        }
    }

    fun routes(): List<TransitRoute> =
        readableDatabase.rawQuery("SELECT code,title,frequency,first_departure,last_departure,stops,active FROM routes ORDER BY rowid", null).use { cursor ->
            buildList {
                while (cursor.moveToNext()) add(TransitRoute(
                    cursor.getString(0), cursor.getString(1), cursor.getString(2), cursor.getString(3),
                    cursor.getString(4), cursor.getString(5).lines().filter(String::isNotBlank), cursor.getInt(6) == 1
                ))
            }
        }

    fun saveRoute(account: Account, route: TransitRoute, originalCode: String?): Boolean {
        check(account.role == Role.Admin)
        val db = writableDatabase
        if (originalCode == null) {
            return db.insertWithOnConflict("routes", null, route.values(), SQLiteDatabase.CONFLICT_IGNORE) != -1L
        }
        require(originalCode == route.code)
        return db.update("routes", route.values(), "code=?", arrayOf(originalCode)) == 1
    }

    fun deleteRoute(account: Account, code: String) {
        check(account.role == Role.Admin)
        writableDatabase.delete("routes", "code=?", arrayOf(code))
    }

    fun favorites(account: Account): Set<String> =
        readableDatabase.rawQuery("SELECT route_code FROM favorites WHERE account_id=?", arrayOf(account.id.toString())).use { cursor ->
            buildSet { while (cursor.moveToNext()) add(cursor.getString(0)) }
        }

    fun setFavorite(account: Account, code: String, favorite: Boolean) {
        if (favorite) {
            writableDatabase.insertWithOnConflict("favorites", null, ContentValues().apply {
                put("account_id", account.id)
                put("route_code", code)
            }, SQLiteDatabase.CONFLICT_IGNORE)
        } else {
            writableDatabase.delete("favorites", "account_id=? AND route_code=?", arrayOf(account.id.toString(), code))
        }
    }

    private fun TransitRoute.values() = ContentValues().apply {
        put("code", code)
        put("title", title)
        put("frequency", frequency)
        put("first_departure", first)
        put("last_departure", last)
        put("stops", stops.joinToString("\n"))
        put("active", if (active) 1 else 0)
    }

    companion object {
        private fun hash(secret: String): String {
            val salt = ByteArray(16).also(SecureRandom()::nextBytes)
            return Base64.encodeToString(salt, Base64.NO_WRAP) + ":" +
                Base64.encodeToString(derive(secret, salt), Base64.NO_WRAP)
        }

        private fun matches(secret: String, stored: String): Boolean {
            val (salt, expected) = stored.split(':').map { Base64.decode(it, Base64.NO_WRAP) }
            return MessageDigest.isEqual(derive(secret, salt), expected)
        }

        private fun derive(secret: String, salt: ByteArray): ByteArray {
            val spec = PBEKeySpec(secret.toCharArray(), salt, 120_000, 256)
            return try {
                SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1").generateSecret(spec).encoded
            } finally {
                spec.clearPassword()
            }
        }
    }
}

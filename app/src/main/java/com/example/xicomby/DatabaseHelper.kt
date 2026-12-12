package com.example.xicomby

import android.content.ContentValues
import android.content.Context
import android.database.DatabaseUtils
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import java.text.Normalizer
import java.util.Locale
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

internal class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, "xicomby.db", null, 3) {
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
        rutasXicotepec().forEach { db.insertOrThrow("routes", null, it.values()) }
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE accounts ADD COLUMN surnames TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE accounts ADD COLUMN address TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE accounts ADD COLUMN phone TEXT NOT NULL DEFAULT ''")
        }
        if (oldVersion < 3) {
            // Las rutas de prueba se cambian por las registradas en Xicomby web.
            db.delete("routes", "code IN ('R-05', 'R-14', 'R-02', 'R-08')", null)
            rutasXicotepec().forEach {
                db.insertWithOnConflict("routes", null, it.values(), SQLiteDatabase.CONFLICT_IGNORE)
            }
        }
    }

    // Las mismas rutas, paradas y horas de servicio que tiene Xicomby web.
    private fun rutasXicotepec() = listOf(
        TransitRoute("R-01", "Centro ⇄ San Antonio", "", "06:30", "21:45", listOf(
            "Centro", "Paradas cerca del campo Rubén González", "Alberca El Zapato",
            "Destacamento Seg. A.I.E. Xicotepec", "Mirador", "Caseta", "San Antonio"
        )),
        TransitRoute("R-02", "Centro ⇄ Morelos", "", "06:15", "20:59", listOf(
            "Centro", "Paradas cerca del campo Rubén González", "Alberca El Zapato",
            "Destacamento Seg. A.I.E. Xicotepec", "Mirador", "Caseta", "Santa Cruz Chica", "Morelos"
        )),
        TransitRoute("R-03", "Centro ⇄ San Isidro", "", "06:15", "20:45", listOf(
            "Centro", "Hospital Integral Xicotepec de Juárez", "Presidencia de San Isidro",
            "Universidad Tecnológica de Xicotepec de Juárez", "Minisúper El Columpio", "San Antonio Y griega"
        ))
    )

    fun registrarPersonal(
        nombre: String,
        apellidos: String,
        direccion: String,
        telefono: String,
        correo: String,
        rol: String,
        password: String,
        recovery: String
    ): Boolean {
        val values = datosPerfil(nombre, apellidos, direccion, telefono, correo).apply {
            put("role", rol)
            put("password", hash(password))
            put("recovery", hash(recovery))
        }
        return writableDatabase.insertWithOnConflict("accounts", null, values, SQLiteDatabase.CONFLICT_IGNORE) != -1L
    }

    fun obtenerPersonal(id: Long): Personal? = readableDatabase.rawQuery(
        "SELECT id, role, name, surnames, address, phone, email FROM accounts WHERE id=?",
        arrayOf(id.toString())
    ).use { cursor ->
        if (!cursor.moveToFirst()) return null
        Personal(
            id = cursor.getLong(0),
            nombre = cursor.getString(2),
            apellidos = cursor.getString(3),
            direccion = cursor.getString(4),
            telefono = cursor.getString(5),
            correo = cursor.getString(6),
            rol = cursor.getString(1)
        )
    }

    fun actualizarPerfil(
        id: Long,
        nombre: String,
        apellidos: String,
        direccion: String,
        telefono: String,
        correo: String
    ): Boolean =
        writableDatabase.updateWithOnConflict(
            "accounts", datosPerfil(nombre, apellidos, direccion, telefono, correo),
            "id=?", arrayOf(id.toString()), SQLiteDatabase.CONFLICT_IGNORE
        ) == 1

    private fun datosPerfil(
        nombre: String,
        apellidos: String,
        direccion: String,
        telefono: String,
        correo: String
    ) = ContentValues().apply {
        put("name", nombre.trim())
        put("surnames", apellidos.trim())
        put("address", direccion.trim())
        put("phone", telefono.trim())
        put("email", correo.trim().lowercase(Locale.ROOT))
    }

    fun login(email: String, rol: String, password: String): Personal? {
        val credentials = credential(email, rol, recovery = false) ?: return null
        return if (matches(password, credentials.second)) obtenerPersonal(credentials.first) else null
    }

    fun resetPassword(email: String, rol: String, recovery: String, newPassword: String): Boolean {
        val credentials = credential(email, rol, recovery = true) ?: return false
        if (!matches(recovery, credentials.second)) return false
        return writableDatabase.update("accounts", ContentValues().apply { put("password", hash(newPassword)) },
            "id=?", arrayOf(credentials.first.toString())) == 1
    }

    private fun credential(email: String, rol: String, recovery: Boolean): Pair<Long, String>? {
        val column = if (recovery) "recovery" else "password"
        return readableDatabase.rawQuery("SELECT id, $column FROM accounts WHERE email=? AND role=?",
            arrayOf(email.trim().lowercase(Locale.ROOT), rol)).use {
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

    fun buscarRutas(busqueda: String, rutas: List<TransitRoute> = routes()): List<TransitRoute> {
        val consulta = normalizarBusqueda(busqueda.trim())
        if (consulta.isEmpty()) return rutas
        return rutas.filter { ruta ->
            consulta in normalizarBusqueda(ruta.code) ||
                consulta in normalizarBusqueda(ruta.title) ||
                ruta.stops.any { consulta in normalizarBusqueda(it) }
        }
    }

    private fun normalizarBusqueda(texto: String): String =
        Normalizer.normalize(texto.lowercase(Locale.ROOT), Normalizer.Form.NFD)
            .replace(ACENTOS, "")

    fun createRoute(account: Personal, route: TransitRoute): Boolean {
        check(account.rol == Personal.ADMINISTRADOR)
        return writableDatabase.insertWithOnConflict(
            "routes", null, route.values(), SQLiteDatabase.CONFLICT_IGNORE
        ) != -1L
    }

    fun updateRoute(account: Personal, original: TransitRoute, title: String, active: Boolean): Boolean {
        check(account.rol == Personal.ADMINISTRADOR)
        val values = ContentValues().apply {
            put("title", title)
            put("active", if (active) 1 else 0)
        }
        return writableDatabase.update(
            "routes", values, "code=? AND title=? AND active=?",
            arrayOf(original.code, original.title, if (original.active) "1" else "0")
        ) == 1
    }

    fun updateStops(account: Personal, original: TransitRoute, stops: List<String>): Boolean {
        check(account.rol == Personal.ADMINISTRADOR)
        val values = ContentValues().apply { put("stops", stops.joinToString("\n")) }
        return writableDatabase.update(
            "routes", values, "code=? AND stops=?",
            arrayOf(original.code, original.stops.joinToString("\n"))
        ) == 1
    }

    fun updateSchedule(account: Personal, original: TransitRoute, cambios: TransitRoute): Boolean {
        check(account.rol == Personal.ADMINISTRADOR)
        val values = ContentValues().apply {
            put("frequency", cambios.frequency)
            put("first_departure", cambios.first)
            put("last_departure", cambios.last)
        }
        return writableDatabase.update(
            "routes", values, "code=? AND frequency=? AND first_departure=? AND last_departure=?",
            arrayOf(original.code, original.frequency, original.first, original.last)
        ) == 1
    }

    fun deleteRoute(account: Personal, code: String): Boolean {
        check(account.rol == Personal.ADMINISTRADOR)
        return writableDatabase.delete("routes", "code=?", arrayOf(code)) == 1
    }

    // Contadores para Inicio y el panel, igual que en ClinicaVeterinaria.
    fun contarRutas(): Long = DatabaseUtils.queryNumEntries(readableDatabase, "routes")

    fun contarRutasActivas(): Long = DatabaseUtils.queryNumEntries(readableDatabase, "routes", "active = 1")

    fun contarFavoritas(account: Personal): Long =
        DatabaseUtils.queryNumEntries(readableDatabase, "favorites", "account_id = ?", arrayOf(account.id.toString()))

    fun contarParadas(): Long = routes().sumOf { it.stops.size }.toLong()

    fun favorites(account: Personal): Set<String> =
        readableDatabase.rawQuery("SELECT route_code FROM favorites WHERE account_id=?", arrayOf(account.id.toString())).use { cursor ->
            buildSet { while (cursor.moveToNext()) add(cursor.getString(0)) }
        }

    fun setFavorite(account: Personal, code: String, favorite: Boolean) {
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
        private val ACENTOS = Regex("\\p{M}+")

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

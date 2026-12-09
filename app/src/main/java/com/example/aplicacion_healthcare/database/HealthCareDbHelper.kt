package com.example.aplicacion_healthcare.database

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class HealthCareDbHelper(context: Context) :
    SQLiteOpenHelper(
        context,
        DATABASE_NAME,
        null,
        DATABASE_VERSION
    ) {

    companion object {
        const val DATABASE_NAME = "HealthCarePlus.db"
        const val DATABASE_VERSION = 9
        const val PACIENTE_ID_DEFAULT = 1


        const val TABLE_ESPECIALIDAD = "especialidades"
        const val COL_ESPECIALIDAD_ID = "id_especialidad"
        const val COL_ESPECIALIDAD_NOMBRE = "nombre"


        const val TABLE_MEDICO = "medicos"
        const val COL_MEDICO_ID = "id_medico"
        const val COL_MEDICO_NOMBRE = "nombre"
        const val COL_MEDICO_PRIMER_APELLIDO = "primer_apellido"
        const val COL_MEDICO_SEGUNDO_APELLIDO = "segundo_apellido"
        const val COL_MEDICO_ESPECIALIDAD_ID = "id_especialidad"
        const val COL_MEDICO_EXPERIENCIA = "anios_experiencia"
        const val COL_MEDICO_CALIFICACION = "calificacion"
        const val COL_MEDICO_DESCRIPCION = "descripcion"
        const val COL_MEDICO_MODALIDAD = "modalidad"
        const val COL_MEDICO_PRECIO = "precio"
        const val COL_MEDICO_FOTO = "foto"
        const val COL_MEDICO_RECIENTE = "ultimo_acceso"


        const val TABLE_PACIENTE = "pacientes"
        const val COL_PACIENTE_ID = "id_paciente"
        const val COL_PACIENTE_CODIGO = "codigo_expediente"
        const val COL_PACIENTE_NOMBRE = "nombre"
        const val COL_PACIENTE_PRIMER_APELLIDO = "primer_apellido"
        const val COL_PACIENTE_SEGUNDO_APELLIDO = "segundo_apellido"
        const val COL_PACIENTE_TIPO_SANGRE = "tipo_sangre"
        const val COL_PACIENTE_ALERGIAS = "alergias"
        const val COL_PACIENTE_CORREO = "correo"
        const val COL_PACIENTE_TELEFONO = "telefono"


        const val TABLE_CITA = "citas"
        const val COL_CITA_ID = "id_cita"
        const val COL_CITA_PACIENTE_ID = "id_paciente"
        const val COL_CITA_MEDICO_ID = "id_medico"
        const val COL_CITA_FECHA_HORA = "fecha_hora"
        const val COL_CITA_FECHA = "fecha"
        const val COL_CITA_HORA = "hora"
        const val COL_CITA_MODALIDAD = "modalidad"
        const val COL_CITA_ESTADO = "estado"
        const val COL_CITA_MOTIVO = "motivo"
        const val COL_CITA_NOTAS = "notas"
        const val COL_CITA_LATITUD = "latitud"
        const val COL_CITA_LONGITUD = "longitud"
        const val COL_CITA_FOTO = "foto_adjunto"


        const val TABLE_MEDICAMENTO = "medicamentos"
        const val COL_MEDICAMENTO_ID = "id_medicamento"
        const val COL_MEDICAMENTO_PACIENTE_ID = "id_paciente"
        const val COL_MEDICAMENTO_NOMBRE = "nombre"
        const val COL_MEDICAMENTO_DOSIS = "dosis"
        const val COL_MEDICAMENTO_HORA_TOMA = "hora_proxima_toma"
        const val COL_MEDICAMENTO_ACTIVO = "activo"


        const val TABLE_EXAMEN = "examenes"
        const val COL_EXAMEN_ID = "id_examen"
        const val COL_EXAMEN_PACIENTE_ID = "id_paciente"
        const val COL_EXAMEN_NOMBRE = "nombre"
        const val COL_EXAMEN_RESULTADO = "resultado"
        const val COL_EXAMEN_ES_NUEVO = "es_nuevo"
        const val COL_EXAMEN_FECHA = "fecha"


        const val TABLE_DOCUMENTO = "documentos_medicos"
        const val COL_DOCUMENTO_ID = "id_documento"
        const val COL_DOCUMENTO_PACIENTE_ID = "id_paciente"
        const val COL_DOCUMENTO_TITULO = "titulo"
        const val COL_DOCUMENTO_TIPO = "tipo"
        const val COL_DOCUMENTO_URL = "url_archivo"
        const val COL_DOCUMENTO_FECHA_EMISION = "fecha_emision"


        const val TABLE_CIRUGIA = "cirugias"
        const val COL_CIRUGIA_ID = "id_cirugia"
        const val COL_CIRUGIA_PACIENTE_ID = "id_paciente"
        const val COL_CIRUGIA_NOMBRE = "nombre"
        const val COL_CIRUGIA_FECHA = "fecha"
        const val COL_CIRUGIA_ETAPAS_TOTALES = "etapas_totales"
        const val COL_CIRUGIA_ETAPAS_COMPLETADAS = "etapas_completadas"
        const val COL_CIRUGIA_ESTADO = "estado"

        val ESTADOS_CIRUGIA = listOf(
            "Programada",
            "En recuperación",
            "Completada",
            "Cancelada"
        )

        val TIPOS_DOCUMENTO = listOf(
            "Receta",
            "Resultado",
            "Orden médica",
            "Informe",
            "Otro"
        )
    }

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {

        val createEspecialidades = """
            CREATE TABLE $TABLE_ESPECIALIDAD (
                $COL_ESPECIALIDAD_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_ESPECIALIDAD_NOMBRE TEXT NOT NULL UNIQUE
            )
        """.trimIndent()

        db.execSQL(createEspecialidades)

        val createMedicos = """
            CREATE TABLE $TABLE_MEDICO (
                $COL_MEDICO_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_MEDICO_NOMBRE TEXT NOT NULL,
                $COL_MEDICO_PRIMER_APELLIDO TEXT NOT NULL,
                $COL_MEDICO_SEGUNDO_APELLIDO TEXT,
                $COL_MEDICO_ESPECIALIDAD_ID INTEGER NOT NULL,
                $COL_MEDICO_EXPERIENCIA INTEGER NOT NULL DEFAULT 0
                    CHECK ($COL_MEDICO_EXPERIENCIA >= 0),
                $COL_MEDICO_CALIFICACION REAL
                    CHECK ($COL_MEDICO_CALIFICACION BETWEEN 0 AND 5),
                FOREIGN KEY ($COL_MEDICO_ESPECIALIDAD_ID)
                REFERENCES $TABLE_ESPECIALIDAD ($COL_ESPECIALIDAD_ID)
            )
        """.trimIndent()

        db.execSQL(createMedicos)

        val createPacientes = """
            CREATE TABLE $TABLE_PACIENTE (
                $COL_PACIENTE_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_PACIENTE_CODIGO TEXT NOT NULL UNIQUE,
                $COL_PACIENTE_NOMBRE TEXT NOT NULL,
                $COL_PACIENTE_PRIMER_APELLIDO TEXT NOT NULL,
                $COL_PACIENTE_SEGUNDO_APELLIDO TEXT,
                $COL_PACIENTE_TIPO_SANGRE TEXT
                    CHECK ($COL_PACIENTE_TIPO_SANGRE IN
                    ('A+','A-','B+','B-','AB+','AB-','O+','O-')),
                $COL_PACIENTE_ALERGIAS TEXT,
                $COL_PACIENTE_CORREO TEXT UNIQUE,
                $COL_PACIENTE_TELEFONO TEXT
            )
        """.trimIndent()

        db.execSQL(createPacientes)

        val createCitas = """
            CREATE TABLE $TABLE_CITA (
                $COL_CITA_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_CITA_PACIENTE_ID INTEGER NOT NULL DEFAULT $PACIENTE_ID_DEFAULT,
                $COL_CITA_MEDICO_ID INTEGER NOT NULL,
                $COL_CITA_FECHA_HORA TEXT NOT NULL,
                $COL_CITA_FECHA TEXT NOT NULL DEFAULT '',
                $COL_CITA_HORA TEXT NOT NULL DEFAULT '',
                $COL_CITA_MODALIDAD TEXT NOT NULL DEFAULT 'Presencial'
                    CHECK ($COL_CITA_MODALIDAD IN ('Presencial','Virtual')),
                $COL_CITA_ESTADO TEXT NOT NULL DEFAULT 'Programada'
                    CHECK ($COL_CITA_ESTADO IN ('Programada','Completada','Cancelada')),
                $COL_CITA_MOTIVO TEXT NOT NULL,
                $COL_CITA_NOTAS TEXT NOT NULL DEFAULT '',
                $COL_CITA_LATITUD REAL,
                $COL_CITA_LONGITUD REAL,
                $COL_CITA_FOTO TEXT NOT NULL DEFAULT '',
                FOREIGN KEY ($COL_CITA_PACIENTE_ID)
                REFERENCES $TABLE_PACIENTE ($COL_PACIENTE_ID) ON DELETE CASCADE,
                FOREIGN KEY ($COL_CITA_MEDICO_ID)
                REFERENCES $TABLE_MEDICO ($COL_MEDICO_ID)
            )
        """.trimIndent()

        db.execSQL(createCitas)

        val createMedicamentos = """
            CREATE TABLE $TABLE_MEDICAMENTO (
                $COL_MEDICAMENTO_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_MEDICAMENTO_PACIENTE_ID INTEGER NOT NULL DEFAULT $PACIENTE_ID_DEFAULT,
                $COL_MEDICAMENTO_NOMBRE TEXT NOT NULL,
                $COL_MEDICAMENTO_DOSIS TEXT NOT NULL,
                $COL_MEDICAMENTO_HORA_TOMA TEXT,
                $COL_MEDICAMENTO_ACTIVO INTEGER NOT NULL DEFAULT 1
                    CHECK ($COL_MEDICAMENTO_ACTIVO IN (0,1)),
                FOREIGN KEY ($COL_MEDICAMENTO_PACIENTE_ID)
                REFERENCES $TABLE_PACIENTE ($COL_PACIENTE_ID) ON DELETE CASCADE
            )
        """.trimIndent()

        db.execSQL(createMedicamentos)

        val createExamenes = """
            CREATE TABLE $TABLE_EXAMEN (
                $COL_EXAMEN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_EXAMEN_PACIENTE_ID INTEGER NOT NULL DEFAULT $PACIENTE_ID_DEFAULT,
                $COL_EXAMEN_NOMBRE TEXT NOT NULL,
                $COL_EXAMEN_RESULTADO TEXT,
                $COL_EXAMEN_ES_NUEVO INTEGER NOT NULL DEFAULT 1
                    CHECK ($COL_EXAMEN_ES_NUEVO IN (0,1)),
                $COL_EXAMEN_FECHA TEXT NOT NULL,
                FOREIGN KEY ($COL_EXAMEN_PACIENTE_ID)
                REFERENCES $TABLE_PACIENTE ($COL_PACIENTE_ID) ON DELETE CASCADE
            )
        """.trimIndent()

        db.execSQL(createExamenes)

        val createDocumentos = """
            CREATE TABLE $TABLE_DOCUMENTO (
                $COL_DOCUMENTO_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_DOCUMENTO_PACIENTE_ID INTEGER NOT NULL DEFAULT $PACIENTE_ID_DEFAULT,
                $COL_DOCUMENTO_TITULO TEXT NOT NULL,
                $COL_DOCUMENTO_TIPO TEXT NOT NULL DEFAULT 'Otro'
                    CHECK ($COL_DOCUMENTO_TIPO IN
                    ('Receta','Resultado','Orden médica','Informe','Otro')),
                $COL_DOCUMENTO_URL TEXT,
                $COL_DOCUMENTO_FECHA_EMISION TEXT,
                FOREIGN KEY ($COL_DOCUMENTO_PACIENTE_ID)
                REFERENCES $TABLE_PACIENTE ($COL_PACIENTE_ID) ON DELETE CASCADE
            )
        """.trimIndent()

        db.execSQL(createDocumentos)

        val createCirugias = """
            CREATE TABLE $TABLE_CIRUGIA (
                $COL_CIRUGIA_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_CIRUGIA_PACIENTE_ID INTEGER NOT NULL DEFAULT $PACIENTE_ID_DEFAULT,
                $COL_CIRUGIA_NOMBRE TEXT NOT NULL,
                $COL_CIRUGIA_FECHA TEXT NOT NULL,
                $COL_CIRUGIA_ETAPAS_TOTALES INTEGER NOT NULL DEFAULT 1
                    CHECK ($COL_CIRUGIA_ETAPAS_TOTALES > 0),
                $COL_CIRUGIA_ETAPAS_COMPLETADAS INTEGER NOT NULL DEFAULT 0
                    CHECK ($COL_CIRUGIA_ETAPAS_COMPLETADAS >= 0),
                $COL_CIRUGIA_ESTADO TEXT NOT NULL DEFAULT 'Programada'
                    CHECK ($COL_CIRUGIA_ESTADO IN
                    ('Programada','En recuperación','Completada','Cancelada')),
                CHECK ($COL_CIRUGIA_ETAPAS_COMPLETADAS <= $COL_CIRUGIA_ETAPAS_TOTALES),
                FOREIGN KEY ($COL_CIRUGIA_PACIENTE_ID)
                REFERENCES $TABLE_PACIENTE ($COL_PACIENTE_ID) ON DELETE CASCADE
            )
        """.trimIndent()

        db.execSQL(createCirugias)

        agregarCamposMedicos(db)
        insertarDatosIniciales(db)
        asignarFotosIniciales(db)
    }

    private fun insertarDatosIniciales(db: SQLiteDatabase) {

        db.execSQL(
            """
            INSERT INTO $TABLE_ESPECIALIDAD ($COL_ESPECIALIDAD_NOMBRE) VALUES
            ('Medicina general'),
            ('Cardiología'),
            ('Dermatología'),
            ('Oftalmología'),
            ('Pediatría')
            """.trimIndent()
        )

        db.execSQL(
            """
            INSERT INTO $TABLE_MEDICO
                ($COL_MEDICO_NOMBRE, $COL_MEDICO_PRIMER_APELLIDO, $COL_MEDICO_SEGUNDO_APELLIDO,
                 $COL_MEDICO_ESPECIALIDAD_ID, $COL_MEDICO_EXPERIENCIA, $COL_MEDICO_CALIFICACION)
            VALUES
            ('Elena', 'Rostova', NULL, 1, 10, 4.8),
            ('Carlos', 'Mendoza', NULL, 2, 15, 4.9),
            ('Mateo', 'Silva', NULL, 3, 8, 4.6),
            ('Sofía', 'Castro', NULL, 4, 12, 4.7),
            ('Lucía', 'Morales', NULL, 5, 7, 4.5)
            """.trimIndent()
        )

        // Paciente id 1
        db.execSQL(
            """
            INSERT INTO $TABLE_PACIENTE
                ($COL_PACIENTE_ID, $COL_PACIENTE_CODIGO, $COL_PACIENTE_NOMBRE,
                 $COL_PACIENTE_PRIMER_APELLIDO, $COL_PACIENTE_SEGUNDO_APELLIDO,
                 $COL_PACIENTE_TIPO_SANGRE, $COL_PACIENTE_ALERGIAS,
                 $COL_PACIENTE_CORREO, $COL_PACIENTE_TELEFONO)
            VALUES
            (1, 'EXP-0001', 'Paciente', 'Demo', NULL, 'O+',
             'Ninguna conocida', 'paciente@healthcare.com', '8888-8888')
            """.trimIndent()
        )

        db.execSQL(
            """
            INSERT INTO $TABLE_CITA
                ($COL_CITA_PACIENTE_ID, $COL_CITA_MEDICO_ID, $COL_CITA_FECHA_HORA, $COL_CITA_FECHA, $COL_CITA_HORA,
                 $COL_CITA_MODALIDAD, $COL_CITA_ESTADO, $COL_CITA_MOTIVO)
            VALUES
            (1, 1, strftime('%Y-%m-%d', 'now', '+1 day') || ' 09:00', strftime('%Y-%m-%d', 'now', '+1 day'), '09:00',
             'Presencial', 'Programada', 'Chequeo general de rutina'),
            (1, 2, strftime('%Y-%m-%d', 'now', '+3 days') || ' 14:30', strftime('%Y-%m-%d', 'now', '+3 days'), '14:30',
             'Presencial', 'Programada', 'Control de presión arterial')
            """.trimIndent()
        )

        db.execSQL(
            """
            INSERT INTO $TABLE_MEDICAMENTO
                ($COL_MEDICAMENTO_PACIENTE_ID, $COL_MEDICAMENTO_NOMBRE, $COL_MEDICAMENTO_DOSIS,
                 $COL_MEDICAMENTO_HORA_TOMA, $COL_MEDICAMENTO_ACTIVO)
            VALUES
            (1, 'Losartán', '50 mg', '08:00', 1),
            (1, 'Ibuprofeno', '400 mg', '12:00', 1),
            (1, 'Amoxicilina', '500 mg', '07:00', 0)
            """.trimIndent()
        )

        db.execSQL(
            """
            INSERT INTO $TABLE_EXAMEN
                ($COL_EXAMEN_PACIENTE_ID, $COL_EXAMEN_NOMBRE, $COL_EXAMEN_RESULTADO,
                 $COL_EXAMEN_ES_NUEVO, $COL_EXAMEN_FECHA)
            VALUES
            (1, 'Hemograma completo', 'Valores dentro del rango normal', 1,
             strftime('%Y-%m-%d', 'now', '-3 days') || ' 08:00'),
            (1, 'Electrocardiograma', 'Ritmo sinusal normal', 0,
             strftime('%Y-%m-%d', 'now', '-30 days') || ' 10:30')
            """.trimIndent()
        )

        db.execSQL(
            """
            INSERT INTO $TABLE_DOCUMENTO
                ($COL_DOCUMENTO_PACIENTE_ID, $COL_DOCUMENTO_TITULO, $COL_DOCUMENTO_TIPO,
                 $COL_DOCUMENTO_URL, $COL_DOCUMENTO_FECHA_EMISION)
            VALUES
            (1, 'Receta de Losartán', 'Receta', NULL, date('now', '-30 days')),
            (1, 'Resultado de hemograma', 'Resultado', NULL, date('now', '-3 days'))
            """.trimIndent()
        )

        db.execSQL(
            """
            INSERT INTO $TABLE_CIRUGIA
                ($COL_CIRUGIA_PACIENTE_ID, $COL_CIRUGIA_NOMBRE, $COL_CIRUGIA_FECHA,
                 $COL_CIRUGIA_ETAPAS_TOTALES, $COL_CIRUGIA_ETAPAS_COMPLETADAS, $COL_CIRUGIA_ESTADO)
            VALUES
            (1, 'Angioplastia coronaria', date('now', '+20 days'), 4, 0, 'Programada'),
            (1, 'Cirugía de cataratas', date('now', '-15 days'), 5, 3, 'En recuperación'),
            (1, 'Apendicectomía', date('now', '-400 days'), 3, 3, 'Completada'),
            (1, 'Extirpación de lunar', date('now', '-60 days'), 2, 0, 'Cancelada')
            """.trimIndent()
        )
    }
    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {
        check(oldVersion >= 5 && newVersion == DATABASE_VERSION) {
            "Version de base de datos no compatible"
        }

        if (oldVersion < 6) {
            agregarColumnaSiFalta(
                db, TABLE_CITA, COL_CITA_FECHA,
                "TEXT NOT NULL DEFAULT ''"
            )

            agregarColumnaSiFalta(
                db, TABLE_CITA, COL_CITA_HORA,
                "TEXT NOT NULL DEFAULT ''"
            )

            agregarColumnaSiFalta(
                db, TABLE_CITA, COL_CITA_NOTAS,
                "TEXT NOT NULL DEFAULT ''"
            )

            agregarColumnaSiFalta(
                db, TABLE_CITA, COL_CITA_LATITUD,
                "REAL"
            )

            agregarColumnaSiFalta(
                db, TABLE_CITA, COL_CITA_LONGITUD,
                "REAL"
            )

            db.execSQL(
                "UPDATE $TABLE_CITA SET " +
                "$COL_CITA_FECHA = substr($COL_CITA_FECHA_HORA, 1, 10), " +
                "$COL_CITA_HORA = substr($COL_CITA_FECHA_HORA, 12, 5) " +
                "WHERE $COL_CITA_FECHA = ''"
            )
        }

        if (oldVersion < 7) {
            agregarCamposMedicos(db)
            asignarFotosIniciales(db)
        }

        if (oldVersion < 8) {
            agregarColumnaSiFalta(
                db,
                TABLE_DOCUMENTO,
                COL_DOCUMENTO_TIPO,
                "TEXT NOT NULL DEFAULT 'Otro'"
            )
            db.execSQL(
                "UPDATE $TABLE_DOCUMENTO SET $COL_DOCUMENTO_TIPO = 'Receta' " +
                    "WHERE $COL_DOCUMENTO_TITULO = 'Receta de Losartán' AND $COL_DOCUMENTO_TIPO = 'Otro'"
            )
            db.execSQL(
                "UPDATE $TABLE_DOCUMENTO SET $COL_DOCUMENTO_TIPO = 'Resultado' " +
                    "WHERE $COL_DOCUMENTO_TITULO = 'Resultado de hemograma' AND $COL_DOCUMENTO_TIPO = 'Otro'"
            )
        }

        if (oldVersion < 9) {
            agregarColumnaSiFalta(
                db,
                TABLE_CITA,
                COL_CITA_FOTO,
                "TEXT NOT NULL DEFAULT ''"
            )
        }
    }

    private fun agregarCamposMedicos(db: SQLiteDatabase) {
        agregarColumnaSiFalta(
            db,
            TABLE_MEDICO,
            COL_MEDICO_DESCRIPCION,
            "TEXT NOT NULL DEFAULT ''"
        )

        agregarColumnaSiFalta(
            db,
            TABLE_MEDICO,
            COL_MEDICO_MODALIDAD,
            "TEXT NOT NULL DEFAULT 'Presencial' CHECK (modalidad IN ('Presencial','Virtual','Ambas'))"
        )

        agregarColumnaSiFalta(
            db,
            TABLE_MEDICO,
            COL_MEDICO_PRECIO,
            "REAL CHECK (precio >= 0)"
        )

        agregarColumnaSiFalta(
            db,
            TABLE_MEDICO,
            COL_MEDICO_FOTO,
            "TEXT NOT NULL DEFAULT ''"
        )

        agregarColumnaSiFalta(
            db,
            TABLE_MEDICO,
            COL_MEDICO_RECIENTE,
            "INTEGER NOT NULL DEFAULT 0"
        )
    }

    private fun asignarFotosIniciales(db: SQLiteDatabase) {
        val medicos = listOf(
            Triple("Elena", "Rostova", "doc_elena"),
            Triple("Carlos", "Mendoza", "doc_carlos"),
            Triple("Mateo", "Silva", "doc_mateo"),
            Triple("Sof\u00eda", "Castro", "doc_oftalmologia"),
            Triple("Luc\u00eda", "Morales", "doc_pediatria")
        )

        medicos.forEach { (nombre, apellido, foto) ->
            db.execSQL(
                "UPDATE $TABLE_MEDICO SET $COL_MEDICO_FOTO = ? " +
                "WHERE $COL_MEDICO_NOMBRE = ? " +
                "AND $COL_MEDICO_PRIMER_APELLIDO = ? " +
                "AND $COL_MEDICO_FOTO = ''",
                arrayOf(foto, nombre, apellido)
            )
        }
    }

    private fun agregarColumnaSiFalta(db: SQLiteDatabase, tabla: String, columna: String, definicion: String) {
        val cursor = db.rawQuery("PRAGMA table_info($tabla)", null)
        val existe = cursor.use {
            var encontrada = false
            while (it.moveToNext()) if (it.getString(it.getColumnIndexOrThrow("name")) == columna) encontrada = true
            encontrada
        }
        if (!existe) db.execSQL("ALTER TABLE $tabla ADD COLUMN $columna $definicion")
    }
}

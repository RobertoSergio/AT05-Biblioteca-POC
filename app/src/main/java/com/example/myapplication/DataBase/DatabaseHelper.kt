package com.example.myapplication.DataBase

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.myapplication.Models.Run
import com.example.myapplication.Models.User

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "RunTracker.db"
        private const val DATABASE_VERSION = 2

        const val TABLE_USERS = "users"
        const val COLUMN_USER_ID = "user_id"
        const val COLUMN_NAME = "name"
        const val COLUMN_EMAIL = "email"
        const val COLUMN_PASSWORD = "password"
        const val COLUMN_CREATED_AT = "created_at"

        const val TABLE_RUNS = "runs"
        const val COLUMN_RUN_ID = "run_id"
        const val COLUMN_USER_ID_FK = "user_id_fk"
        const val COLUMN_TITLE = "title"
        const val COLUMN_DISTANCE = "distance"
        const val COLUMN_DURATION = "duration"
        const val COLUMN_PACE = "pace"
        const val COLUMN_CALORIES = "calories"
        const val COLUMN_DATE = "date"
        const val COLUMN_ROUTE_DATA = "route_data"
        const val COLUMN_NOTES = "notes"
    }

    override fun onCreate(db: SQLiteDatabase) {
        // Criar tabela de usuários
        val createUsersTable = """
            CREATE TABLE $TABLE_USERS (
                $COLUMN_USER_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_NAME TEXT NOT NULL,
                $COLUMN_EMAIL TEXT UNIQUE NOT NULL,
                $COLUMN_PASSWORD TEXT NOT NULL,
                $COLUMN_CREATED_AT TEXT DEFAULT CURRENT_TIMESTAMP
            )
        """.trimIndent()

        val createRunsTable = """
            CREATE TABLE $TABLE_RUNS (
                $COLUMN_RUN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_USER_ID_FK INTEGER NOT NULL,
                $COLUMN_TITLE TEXT NOT NULL,
                $COLUMN_DISTANCE REAL NOT NULL,
                $COLUMN_DURATION INTEGER NOT NULL,
                $COLUMN_PACE REAL,
                $COLUMN_CALORIES REAL,
                $COLUMN_DATE TEXT NOT NULL,
                $COLUMN_ROUTE_DATA TEXT,
                $COLUMN_NOTES TEXT,
                FOREIGN KEY ($COLUMN_USER_ID_FK) REFERENCES $TABLE_USERS($COLUMN_USER_ID) ON DELETE CASCADE
            )
        """.trimIndent()

        db.execSQL(createUsersTable)
        db.execSQL(createRunsTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_RUNS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        onCreate(db)
    }

    fun addUser(name: String, email: String, password: String): Long {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_NAME, name)
            put(COLUMN_EMAIL, email)
            put(COLUMN_PASSWORD, password)
        }
        return db.insert(TABLE_USERS, null, values)
    }

    fun getUser(email: String, password: String): User? {
        val db = this.readableDatabase
        val query = """
            SELECT * FROM $TABLE_USERS 
            WHERE $COLUMN_EMAIL = ? AND $COLUMN_PASSWORD = ?
        """.trimIndent()

        val cursor = db.rawQuery(query, arrayOf(email, password))
        return if (cursor.moveToFirst()) {
            User(
                id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_ID)),
                name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME)),
                email = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL)),
                password = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PASSWORD))
            )
        } else {
            null
        }.also { cursor.close() }
    }

    fun checkEmailExists(email: String): Boolean {
        val db = this.readableDatabase
        val query = "SELECT * FROM $TABLE_USERS WHERE $COLUMN_EMAIL = ?"
        val cursor = db.rawQuery(query, arrayOf(email))
        val exists = cursor.count > 0
        cursor.close()
        return exists
    }

    fun getUserById(userId: Int): User? {
        val db = this.readableDatabase
        val query = "SELECT * FROM $TABLE_USERS WHERE $COLUMN_USER_ID = ?"
        val cursor = db.rawQuery(query, arrayOf(userId.toString()))
        return if (cursor.moveToFirst()) {
            User(
                id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_ID)),
                name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME)),
                email = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL)),
                password = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PASSWORD))
            )
        } else {
            null
        }.also { cursor.close() }
    }

    fun addRun(run: Run): Long {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_USER_ID_FK, run.userId)
            put(COLUMN_TITLE, run.title)
            put(COLUMN_DISTANCE, run.distance)
            put(COLUMN_DURATION, run.duration)
            put(COLUMN_PACE, run.pace)
            put(COLUMN_CALORIES, run.calories)
            put(COLUMN_DATE, run.date)
            put(COLUMN_ROUTE_DATA, run.routeData)
            put(COLUMN_NOTES, run.notes)
        }
        return db.insert(TABLE_RUNS, null, values)
    }

    fun getRunsByUser(userId: Int): List<Run> {
        val runs = mutableListOf<Run>()
        val db = this.readableDatabase
        val query = """
            SELECT * FROM $TABLE_RUNS 
            WHERE $COLUMN_USER_ID_FK = ? 
            ORDER BY $COLUMN_DATE DESC
        """.trimIndent()

        val cursor = db.rawQuery(query, arrayOf(userId.toString()))

        while (cursor.moveToNext()) {
            runs.add(
                Run(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_RUN_ID)),
                    userId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_ID_FK)),
                    title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE)),
                    distance = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_DISTANCE)),
                    duration = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_DURATION)),
                    pace = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_PACE)),
                    calories = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_CALORIES)),
                    date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE)),
                    routeData = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ROUTE_DATA)),
                    notes = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTES))
                )
            )
        }
        cursor.close()
        return runs
    }

    fun getRunById(runId: Int): Run? {
        val db = this.readableDatabase
        val query = "SELECT * FROM $TABLE_RUNS WHERE $COLUMN_RUN_ID = ?"
        val cursor = db.rawQuery(query, arrayOf(runId.toString()))
        return if (cursor.moveToFirst()) {
            Run(
                id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_RUN_ID)),
                userId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_ID_FK)),
                title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE)),
                distance = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_DISTANCE)),
                duration = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_DURATION)),
                pace = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_PACE)),
                calories = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_CALORIES)),
                date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE)),
                routeData = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ROUTE_DATA)),
                notes = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTES))
            )
        } else {
            null
        }.also { cursor.close() }
    }

    fun deleteRun(runId: Int): Int {
        val db = this.writableDatabase
        return db.delete(TABLE_RUNS, "$COLUMN_RUN_ID = ?", arrayOf(runId.toString()))
    }

    fun updateRun(run: Run): Int {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_TITLE, run.title)
            put(COLUMN_NOTES, run.notes)
        }
        return db.update(TABLE_RUNS, values, "$COLUMN_RUN_ID = ?", arrayOf(run.id.toString()))
    }
}
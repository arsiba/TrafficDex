package io.github.trafficdex.app

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

class Album(context: Context) : SQLiteOpenHelper(context, "collection.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE finds(id INTEGER PRIMARY KEY AUTOINCREMENT, type INTEGER NOT NULL, length INTEGER, width INTEGER, peak INTEGER, model TEXT)"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) =
        error("Missing migration")

    private val changes = MutableStateFlow(0L)

    private fun changed() {
        changes.update { it + 1 }
    }

    val summaries = changes.conflateChanges()

    private fun StateFlow<Long>.conflateChanges() =
        map {
                delay(150)
                val rows =
                    readableDatabase
                        .rawQuery(
                            "SELECT id,type,length,width,peak,model FROM finds ORDER BY id DESC",
                            null,
                        )
                        .use { c ->
                            buildList {
                                while (c.moveToNext()) {
                                    fun num(i: Int) = if (c.isNull(i)) null else c.getInt(i)
                                    add(
                                        Find(
                                            c.getLong(0),
                                            Profile(c.getInt(1), num(2), num(3)),
                                            num(4),
                                            c.getString(5),
                                        )
                                    )
                                }
                            }
                        }
                Summary(rows)
            }
            .flowOn(Dispatchers.IO)

    fun insert(p: Profile): Long {
        val id =
            writableDatabase.insertOrThrow(
                "finds",
                null,
                ContentValues().apply {
                    put("type", p.type)
                    put("length", p.length)
                    put("width", p.width)
                },
            )
        changed()
        return id
    }

    fun record(id: Long, peak: Int) {
        writableDatabase.execSQL("UPDATE finds SET peak=? WHERE id=?", arrayOf<Any>(peak, id))
        changed()
    }

    suspend fun choose(item: Find, model: String?) =
        withContext(Dispatchers.IO) {
            val checked = item.confirm(model)
            writableDatabase.update(
                "finds",
                ContentValues().apply { put("model", checked.model) },
                "id=?",
                arrayOf(item.id.toString()),
            )
            changed()
        }

    suspend fun reset() =
        withContext(Dispatchers.IO) {
            writableDatabase.delete("finds", null, null)
            changed()
        }
}

package com.example.quizquiz.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        QuizResultEntity::class,
        CachedQuestionEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class QuizDatabase : RoomDatabase() {

    abstract fun quizResultDao(): QuizResultDao

    abstract fun cachedQuestionDao(): CachedQuestionDao

    companion object {

        @Volatile
        private var INSTANCE: QuizDatabase? = null

        private val MIGRATION_1_2 =
            object : Migration(1, 2) {

                override fun migrate(
                    db: SupportSQLiteDatabase
                ) {

                    db.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS cached_questions (
                            category TEXT NOT NULL,
                            difficulty TEXT NOT NULL,
                            quizType TEXT NOT NULL,
                            questionText TEXT NOT NULL,
                            answersJson TEXT NOT NULL,
                            correctAnswersJson TEXT NOT NULL,
                            PRIMARY KEY(
                                category,
                                difficulty,
                                quizType,
                                questionText
                            )
                        )
                        """.trimIndent()
                    )
                }
            }

        fun getDatabase(
            context: Context
        ): QuizDatabase {

            return INSTANCE ?: synchronized(this) {

                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    QuizDatabase::class.java,
                    "quiz_database"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also {
                        INSTANCE = it
                    }
            }
        }
    }
}

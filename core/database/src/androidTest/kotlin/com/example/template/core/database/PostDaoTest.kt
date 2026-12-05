package com.example.template.core.database

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.template.core.database.dao.PostDao
import com.example.template.core.database.model.PostEntity
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PostDaoTest {

    private lateinit var database: TemplateDatabase
    private lateinit var dao: PostDao

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, TemplateDatabase::class.java).build()
        dao = database.postDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun upsertAll_insertsAndUpdates() = runTest {
        dao.upsertAll(listOf(post(1, "a"), post(2, "b")))
        dao.upsertAll(listOf(post(1, "a-updated")))

        val posts = dao.observeAll().first()

        assertThat(posts.map { it.title }).containsExactly("a-updated", "b").inOrder()
    }

    @Test
    fun deleteAllExcept_removesStaleRows() = runTest {
        dao.upsertAll(listOf(post(1), post(2), post(3)))

        dao.deleteAllExcept(listOf(2))

        assertThat(dao.observeAll().first().map { it.id }).containsExactly(2)
    }

    @Test
    fun observeById_returnsNullWhenMissing() = runTest {
        assertThat(dao.observeById(42).first()).isNull()
    }

    private fun post(id: Int, title: String = "title $id") = PostEntity(
        id = id,
        userId = 1,
        title = title,
        body = "body",
        syncedAt = 0L,
    )
}

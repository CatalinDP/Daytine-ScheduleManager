package io.github.catalindp.dailytask.repository

import io.github.catalindp.dailytask.dao.UserDao
import io.github.catalindp.dailytask.model.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import java.time.LocalTime

class UserRepositoryImpl(
    private val userDao: UserDao
): UserRepository {
    override val user: Flow<User?> = userDao.observeUser()

    override suspend fun upsertUser(user: User) {
        userDao.upsertUser(user)
    }

    override suspend fun setUserName(name: String) {
        userDao.updateUserName(name)
    }

    override suspend fun setStartingTime(time: LocalTime) {
        userDao.updateStartingTime(time)
    }
}

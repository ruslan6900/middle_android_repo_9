package ru.yandex.loginapp

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    private lateinit var viewModel: LoginViewModel
    private val testDispatcher: TestDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        viewModel = LoginViewModel()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `empty login fields show empty fields error`() = runTest {
        viewModel.login("", "")

        assertEquals(LoginScreenState.EmptyFieldsError, viewModel.state.value)
    }

    @Test
    fun `wrong email shows email validation error`() = runTest {
        viewModel.login("wrong-email", "password")

        assertEquals(LoginScreenState.EmailValidationError, viewModel.state.value)
    }

    @Test
    fun `valid login shows loading state`() = runTest {
        viewModel.login("student@yandex.ru", "password")
        testDispatcher.scheduler.runCurrent()

        assertEquals(LoginScreenState.Loading, viewModel.state.value)
    }

    @Test
    fun `valid login shows success after delay`() = runTest {
        viewModel.login("student@yandex.ru", "password")
        testDispatcher.scheduler.runCurrent()
        testDispatcher.scheduler.advanceTimeBy(3000)
        testDispatcher.scheduler.runCurrent()

        assertEquals(LoginScreenState.Success, viewModel.state.value)
    }
}

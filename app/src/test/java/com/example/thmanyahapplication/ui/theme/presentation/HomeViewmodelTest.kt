package com.example.thmanyahapplication.ui.theme.presentation

import app.cash.turbine.test
import com.example.thmanyahapplication.data.model.HomeSection
import com.example.thmanyahapplication.data.model.UIState
import com.example.thmanyahapplication.domain.GetHomeSectionsUseCase
import com.example.thmanyahapplication.domain.SearchUseCase
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.test.TestCoroutineScheduler


@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewmodelTest : FunSpec({

    val scheduler = TestCoroutineScheduler()
    val dispatcher = StandardTestDispatcher(scheduler)

    lateinit var getHomeSectionsUseCase: GetHomeSectionsUseCase
    lateinit var searchUseCase: SearchUseCase
    lateinit var sut: HomeViewmodel

    fun section(name: String = "S"): HomeSection =
        HomeSection(
            name = name,
            type = "square",
            contentType = "podcast",
            order = "0",
            content = emptyList()
        )

    beforeTest {
        Dispatchers.setMain(dispatcher)
        getHomeSectionsUseCase = mockk(relaxed = true)
        searchUseCase = mockk()

        coEvery { getHomeSectionsUseCase.invoke() } returns emptyFlow()

        sut = HomeViewmodel(
            getHomeSectionsUseCase = getHomeSectionsUseCase,
            searchUseCase = searchUseCase
        )
    }

    afterTest {
        Dispatchers.resetMain()
    }

    test("initial searchUiState is Empty") {
        sut.searchUiState.value shouldBe UIState.Empty()
    }

    test("debounce: does not call search before 200ms; emits Loading then Success after 200ms") {
        runTest(dispatcher) {
            val expected = listOf(section("result"))

            // ✅ Add tiny delay so Loading is observable (StateFlow can skip it if result is immediate)
            coEvery { searchUseCase.invoke("w") } coAnswers {
                delay(1)
                UIState.Success(expected)
            }

            sut.searchUiState.test {
                // stateIn initial value
                awaitItem() shouldBe UIState.Empty()

                sut.onQueryChange("w")
                runCurrent()

                // before debounce finishes
                advanceTimeBy(199)
                runCurrent()
                expectNoEvents()
                coVerify(exactly = 0) { searchUseCase.invoke("w") }

                // finish debounce
                advanceTimeBy(1)
                runCurrent()

                awaitItem() shouldBe UIState.Loading()

                advanceTimeBy(1)
                runCurrent()

                awaitItem() shouldBe UIState.Success(expected)

                coVerify(exactly = 1) { searchUseCase.invoke("w") }
                cancelAndIgnoreRemainingEvents()
            }
        }
    }

    test("distinctUntilChanged: typing same query twice triggers only one call") {
        runTest(dispatcher) {
            coEvery { searchUseCase.invoke("abc") } coAnswers {
                delay(1)
                UIState.Success(emptyList())
            }

            sut.searchUiState.test {
                awaitItem() shouldBe UIState.Empty()

                sut.onQueryChange("abc")
                runCurrent()

                advanceTimeBy(200)
                runCurrent()

                awaitItem() shouldBe UIState.Loading()

                advanceTimeBy(1)
                runCurrent()

                awaitItem() shouldBe UIState.Success(emptyList())

                // same query again -> should NOT trigger
                sut.onQueryChange("abc")
                runCurrent()

                advanceTimeBy(500)
                runCurrent()

                expectNoEvents()
                coVerify(exactly = 1) { searchUseCase.invoke("abc") }

                cancelAndIgnoreRemainingEvents()
            }
        }
    }
})

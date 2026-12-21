package com.drivetheory.app.di

import com.drivetheory.app.data.datastore.PreferencesStore
import com.drivetheory.app.data.repository.BankRepositoryImpl
import com.drivetheory.app.data.repository.ProgressRepositoryImpl
import com.drivetheory.app.data.repository.SettingsRepositoryImpl
import com.drivetheory.app.data.source.BankDataSource
import com.drivetheory.app.domain.repository.BankRepository
import com.drivetheory.app.domain.repository.ProgressRepository
import com.drivetheory.app.domain.repository.SettingsRepository
import com.drivetheory.app.domain.usecase.bank.GetBankUseCase
import com.drivetheory.app.domain.usecase.bank.GetGuideUseCase
import com.drivetheory.app.domain.usecase.bank.GetSignsUseCase
import com.drivetheory.app.domain.usecase.drive.GetDrivesUseCase
import com.drivetheory.app.domain.usecase.exam.BuildMockExamUseCase
import com.drivetheory.app.domain.usecase.exam.GradeExamUseCase
import com.drivetheory.app.domain.usecase.exam.SaveExamResultUseCase
import com.drivetheory.app.domain.usecase.practice.GetPracticeQuestionsUseCase
import com.drivetheory.app.domain.usecase.practice.RecordAnswerUseCase
import com.drivetheory.app.domain.usecase.progress.ObserveProgressOverviewUseCase
import com.drivetheory.app.domain.usecase.progress.ResetProgressUseCase
import com.drivetheory.app.domain.usecase.settings.ObserveSettingsUseCase
import com.drivetheory.app.domain.usecase.settings.SetCountryUseCase
import com.drivetheory.app.domain.usecase.settings.SetLanguageUseCase
import com.drivetheory.app.domain.usecase.settings.SetTestDateUseCase
import com.drivetheory.app.domain.usecase.settings.SetThemeUseCase
import com.drivetheory.app.domain.usecase.progress.GetTodayUseCase
import com.drivetheory.app.domain.usecase.progress.ObserveStudySummaryUseCase
import com.drivetheory.app.ui.drive.DriveViewModel
import com.drivetheory.app.ui.drive.DrivesViewModel
import com.drivetheory.app.ui.exam.ExamViewModel
import com.drivetheory.app.ui.guide.GuideViewModel
import com.drivetheory.app.ui.home.HomeViewModel
import com.drivetheory.app.ui.practice.PracticeArgs
import com.drivetheory.app.ui.practice.PracticeViewModel
import com.drivetheory.app.ui.root.RootViewModel
import com.drivetheory.app.ui.settings.SettingsViewModel
import com.drivetheory.app.ui.signs.SignsViewModel
import kotlinx.serialization.json.Json
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/** Platform bindings: the DataStore file location. */
expect val targetModule: Module

val appModule = module {

    // Data
    single { Json { ignoreUnknownKeys = true } }
    single { BankDataSource(get()) }
    single { PreferencesStore(get()) }
    single<BankRepository> { BankRepositoryImpl(get()) }
    single<SettingsRepository> { SettingsRepositoryImpl(get()) }
    single<ProgressRepository> { ProgressRepositoryImpl(get(), get()) }

    // Use cases
    factory { ObserveSettingsUseCase(get()) }
    factory { SetCountryUseCase(get()) }
    factory { SetLanguageUseCase(get()) }
    factory { SetThemeUseCase(get()) }
    factory { SetTestDateUseCase(get()) }
    factory { GetTodayUseCase() }
    factory { ObserveStudySummaryUseCase(get(), get(), get()) }
    factory { GetBankUseCase(get()) }
    factory { GetGuideUseCase(get()) }
    factory { GetSignsUseCase(get()) }
    factory { GetPracticeQuestionsUseCase(get(), get()) }
    factory { RecordAnswerUseCase(get()) }
    factory { BuildMockExamUseCase(get()) }
    factory { GradeExamUseCase() }
    factory { SaveExamResultUseCase(get()) }
    factory { ObserveProgressOverviewUseCase(get(), get()) }
    factory { ResetProgressUseCase(get()) }
    factory { GetDrivesUseCase(get()) }

    // ViewModels
    viewModel { RootViewModel(get(), get(), get()) }
    viewModel { HomeViewModel(get(), get(), get()) }
    viewModel { (args: PracticeArgs) -> PracticeViewModel(args, get(), get(), get(), get()) }
    viewModel { ExamViewModel(get(), get(), get(), get()) }
    viewModel { SignsViewModel(get(), get()) }
    viewModel { GuideViewModel(get(), get()) }
    viewModel { DrivesViewModel(get(), get(), get()) }
    viewModel { (id: String) -> DriveViewModel(id, get(), get(), get()) }
    viewModel { SettingsViewModel(get(), get(), get(), get(), get(), get(), get()) }
}

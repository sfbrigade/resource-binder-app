package org.sfcivictech.android.shared.resourcebinder.di

import org.koin.core.module.Module
import org.koin.dsl.module
import org.sfcivictech.android.shared.resourcebinder.db.DriverFactory
import org.sfcivictech.android.shared.resourcebinder.db.ResourceBinderDatabase
import org.sfcivictech.android.shared.resourcebinder.directory.DirectoryBootstrap
import org.sfcivictech.android.shared.resourcebinder.directory.DirectoryRepository
import org.sfcivictech.android.shared.resourcebinder.directory.DirectorySnapshotLoader
import org.sfcivictech.android.shared.resourcebinder.directory.SqlDirectoryRepository

fun sharedModule(driverFactory: DriverFactory, readBundledSnapshot: () -> String): Module = module {
    single { ResourceBinderDatabase(driverFactory.create()) }
    single { DirectorySnapshotLoader(get()) }
    single<DirectoryRepository> { SqlDirectoryRepository(get()) }
    single { DirectoryBootstrap(get(), get(), readBundledSnapshot) }
}

package org.delcom.pam_2026_ifs23042_proyek1_fe.module

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import org.delcom.pam_2026_ifs23042_proyek1_fe.network.wisata.service.IWisataRepository
import org.delcom.pam_2026_ifs23042_proyek1_fe.network.wisata.service.WisataAppContainer
import org.delcom.pam_2026_ifs23042_proyek1_fe.prefs.AuthTokenPref

@Module
@InstallIn(SingletonComponent::class)
object WisataModule {

    @Provides
    fun provideWisataRepository(
        authTokenPref: AuthTokenPref
    ): IWisataRepository {
        return WisataAppContainer(authTokenPref).wisataRepository
    }
}
package com.runtrack.profile

import com.runtrack.diary.GatewayResult
import com.runtrack.domain.profile.BodyProfile
import com.runtrack.domain.profile.Gender
import com.runtrack.error.AppError
import com.runtrack.i18n.Language
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

class ProfileControllerTest {
    private val gateway = FakeProfileGateway()
    private val controller = ProfileController(gateway, language = { Language.RUSSIAN })
    private val state get() = controller.state.value

    @Test
    fun emptyFormCannotEraseProfileThatDidNotLoad() = runTest {
        gateway.failure = AppError.NoConnection
        controller.load()
        controller.changeForm(ProfileForm(height = "180"))
        controller.save()
        assertEquals(0, gateway.saves)
        assertFalse(state.canSave)

        gateway.failure = null
        controller.load()
        assertEquals(ProfileForm(Gender.MALE, "180", "72,5", ""), state.form)
    }

    @Test
    fun savesChangesAndKeepsThemOnFailure() = runTest {
        controller.load()
        assertFalse(state.canSave, "ничего не изменили")

        val edited = state.form.copy(weight = "71.5", stepLength = "")
        controller.changeForm(edited)
        controller.load()
        assertEquals(edited, state.form, "повторная загрузка не стирает правку")

        gateway.failure = AppError.NoConnection
        controller.save()
        assertEquals(edited, state.form)
        assertEquals(AppError.NoConnection, state.error)

        gateway.failure = null
        controller.save()
        assertEquals(71_500, state.profile?.weightGrams)
        assertEquals("71,5", state.form.weight)
        assertFalse(state.canSave)
    }

    @Test
    fun formAcceptsOnlyPlausibleNumbers() {
        assertEquals(BodyProfile(), ProfileForm(height = " ").toProfile())
        assertEquals(BodyProfile(null, 250, 20_000, 30), ProfileForm(null, " 250 ", "20", "30").toProfile())
        listOf("99", "251", "-180", "1.8", "180см", "١٨٠", "1e2", "<b>").forEach {
            assertNull(ProfileForm(height = it).toProfile(), it)
        }
        listOf("19,9", "300,1", "72,55", "72,", ",5", "999").forEach { assertNull(ProfileForm(weight = it).toProfile(), it) }
        listOf("29", "251", "0").forEach { assertNull(ProfileForm(stepLength = it).toProfile(), it) }
        assertTrue(ProfileForm(weight = "300,0").isWeightValid)
    }
}

private class FakeProfileGateway : ProfileGateway {
    var failure: AppError? = null
    var saves = 0
    private var profile = BodyProfile(Gender.MALE, 180, 72_500)

    override suspend fun load() = answer()

    override suspend fun save(profile: BodyProfile): GatewayResult<BodyProfile> {
        saves++
        if (failure == null) this.profile = profile
        return answer()
    }

    private fun answer(): GatewayResult<BodyProfile> = failure?.let { GatewayResult.Failure(it) } ?: GatewayResult.Success(profile)
}

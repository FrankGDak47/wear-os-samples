package com.example.wear.tiles.messaging

import android.app.Application
import android.graphics.Color
import androidx.test.core.app.ApplicationProvider
import androidx.wear.protolayout.DeviceParametersBuilders
import androidx.wear.protolayout.LayoutElementBuilders
import androidx.wear.protolayout.material3.Button
import androidx.wear.protolayout.material3.ButtonColors
import androidx.wear.protolayout.material3.Text
import androidx.wear.protolayout.material3.TitleCard
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class LayoutTest {
    private val context = ApplicationProvider.getApplicationContext<Application>()
    private val largeScreen = DeviceParametersBuilders.DeviceParameters.Builder()
        .setScreenWidthDp(227)
        .setScreenHeightDp(227)
        .build()
    private val smallScreen = DeviceParametersBuilders.DeviceParameters.Builder()
        .setScreenWidthDp(192)
        .setScreenHeightDp(192)
        .build()

    @Test
    fun tileLayout_onLargeScreen_shows6Contacts() {
        val contacts = getMockLocalContacts()

        val layout = tileLayout(context, largeScreen, contacts).toProto() as LayoutElementBuilders.Layout

        val column = layout.root as LayoutElementBuilders.Column
        val topRow = column.contents[0] as LayoutElementBuilders.Row
        val bottomRow = column.contents[2] as LayoutElementBuilders.Row
        assertThat(topRow.contents).hasSize(3)
        assertThat(bottomRow.contents).hasSize(3)
    }

    @Test
    fun tileLayout_onSmallScreen_shows4Contacts() {
        val contacts = getMockLocalContacts()

        val layout = tileLayout(context, smallScreen, contacts).toProto() as LayoutElementBuilders.Layout

        val column = layout.root as LayoutElementBuilders.Column
        val topRow = column.contents[0] as LayoutElementBuilders.Row
        val bottomRow = column.contents[2] as LayoutElementBuilders.Row
        assertThat(topRow.contents).hasSize(2)
        assertThat(bottomRow.contents).hasSize(2)
    }

    @Test
    fun tileLayout_onLargeScreen_with1Contact_showsTitle() {
        val contacts = getMockLocalContacts().subList(0, 1)

        val layout = tileLayout(context, largeScreen, contacts)

        val primaryLayout = layout.toProto() as LayoutElementBuilders.PrimaryLayout
        val title = primaryLayout.primaryLabelText as Text
        assertThat(title.text.value).isEqualTo("Contacts")
    }

    @Test
    fun tileLayout_onLargeScreen_with6Contacts_hidesTitle() {
        val contacts = getMockLocalContacts()

        val layout = tileLayout(context, largeScreen, contacts)

        val primaryLayout = layout.toProto() as LayoutElementBuilders.PrimaryLayout
        assertThat(primaryLayout.primaryLabelText).isNull()
    }

    @Test
    fun buttonColorsByIndex_returnsCorrectColors() {
        val materialScope = materialScope(
            context,
            largeScreen,
            colorScheme = Color.valueOf(Color.WHITE),
            allowDynamicTheme = false
        )
        val colors = with(materialScope) { buttonColorsByIndex(0) }
        assertThat(colors.labelColor.argb).isEqualTo(materialScope.colorScheme.onPrimary.argb)

        val colors2 = with(materialScope) { buttonColorsByIndex(1) }
        assertThat(colors2.labelColor.argb).isEqualTo(materialScope.colorScheme.onSecondary.argb)

        val colors3 = with(materialScope) { buttonColorsByIndex(2) }
        assertThat(colors3.labelColor.argb).isEqualTo(materialScope.colorScheme.onTertiary.argb)
    }

    @Test
    fun buttonColorsByIndex_handlesLargeIndex() {
        val materialScope = materialScope(
            context,
            largeScreen,
            colorScheme = Color.valueOf(Color.WHITE),
            allowDynamicTheme = false
        )
        val colors = with(materialScope) { buttonColorsByIndex(3) }
        assertThat(colors.labelColor.argb).isEqualTo(materialScope.colorScheme.onPrimary.argb)
    }
}

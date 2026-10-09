package it.privapic

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * End-to-end: pick → clean → share.
 * The PhotoPicker is a system UI, so a full run needs an Intents stub or a
 * pre-seeded MediaStore image. This skeleton verifies the launch state only.
 */
@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class CleanFlowTest {

    @get:Rule(order = 0) val hiltRule = HiltAndroidRule(this)
    @get:Rule(order = 1) val composeRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun setUp() = hiltRule.inject()

    @Test
    fun homeShowsPickButton() {
        composeRule.onNodeWithText("Pick photos").assertIsDisplayed()
    }

    // TODO: stub PhotoPicker result with Espresso-Intents, assert InspectScreen shows GPS row,
    //       tap "Clean", assert "Done" and "Share" appear, verify share intent via Intents.intended().
}

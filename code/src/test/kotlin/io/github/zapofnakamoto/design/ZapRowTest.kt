package io.github.zapofnakamoto.design

import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import whitewallet.brand.ui.MintPattern
import whitewallet.brand.ui.NoteFaceParams
import whitewallet.brand.ui.NoteFacePlace
import whitewallet.brand.ui.NoteFaceSize
import whitewallet.brand.ui.NoteStatus

/** A zap's row in the Zaps tab: a handed-out zap shows the user's comment on it (who it's for), in the row. */
@RunWith(RobolectricTestRunner::class)
class ZapRowTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun aHandedOutZapShowsItsComment() {
        compose.setContent {
            ZapNote(
                NoteFaceParams(
                    NoteFaceSize.Row,
                    amount = "₿500",
                    amountMsat = 500_000,
                    place = NoteFacePlace.Shared,
                    status = NoteStatus.Waiting,
                    mint = "mint.example",
                    pattern = MintPattern.of("mint.example"),
                    certified = true,
                    comment = "for Anna",
                ),
                Modifier,
            )
        }
        compose.onNodeWithText("for Anna").assertExists()
    }
}

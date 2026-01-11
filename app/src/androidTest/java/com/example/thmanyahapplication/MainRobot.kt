package com.example.thmanyahapplication

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import com.example.thmanyahapplication.data.model.TestTags
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.text.AnnotatedString

class MainRobot(private val rule: ComposeTestRule) {

    fun goToHome(): MainRobot {
        rule.onNodeWithTag(TestTags.Tabs.HOME).performClick()
        return this
    }

    fun goToAccount(): MainRobot {
        rule.onNodeWithTag(TestTags.Tabs.ACCOUNT).performClick()
        return this
    }

    fun assertHomeVisible(): MainRobot {
        rule.onNodeWithTag(TestTags.Screens.HOME).assertExists()
        return this
    }


    fun assertAccountVisible(): MainRobot {
        rule.onNodeWithTag(TestTags.Screens.ACCOUNT).assertExists()
        return this
    }

    fun goToSearch(): MainRobot {
        rule.onNodeWithTag(TestTags.Tabs.SEARCH).performClick()
        return this
    }

    fun assertSearchVisible(): MainRobot {
        rule.onNodeWithTag(TestTags.Screens.SEARCH).assertExists()
        return this
    }

    fun typeSearch(text: String): MainRobot {
        rule.onNodeWithTag(TestTags.Search.FIELD).performTextClearance()
        rule.onNodeWithTag(TestTags.Search.FIELD).performTextInput(text)
        return this
    }

    fun assertSearchFieldHas(text: String): MainRobot {
        rule.onNodeWithTag(TestTags.Search.FIELD).assert(
            SemanticsMatcher.expectValue(
                SemanticsProperties.EditableText,
                AnnotatedString(text)
            )
        )
        return this
    }
}

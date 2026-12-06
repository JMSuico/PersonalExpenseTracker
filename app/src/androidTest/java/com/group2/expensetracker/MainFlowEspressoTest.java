package com.group2.expensetracker;

import static androidx.test.espresso.Espresso.onData;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.Espresso.pressBack;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.RootMatchers.isDialog;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.anything;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;

import android.content.Context;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.group2.expensetracker.database.ExpenseContract;
import com.group2.expensetracker.storage.PreferencesHelper;
import com.group2.expensetracker.ui.MainActivity;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Full-stack Espresso end-to-end tests covering UI interactions, Intents,
 * floating modals, Card/Table view switching, debounced search, Settings, and SQLite persistence.
 */
@RunWith(AndroidJUnit4.class)
public class MainFlowEspressoTest {

    private Context context;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        context.deleteDatabase(ExpenseContract.DB_NAME);
        context.deleteSharedPreferences(PreferencesHelper.PREF_NAME);
    }

    @After
    public void tearDown() {
        context.deleteDatabase(ExpenseContract.DB_NAME);
        context.deleteSharedPreferences(PreferencesHelper.PREF_NAME);
    }

    @Test
    public void fullCrudAndInteractiveWorkspaceFlow_worksEndToEnd() throws InterruptedException {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            onView(withId(R.id.tvKpiTotalCount)).check(matches(withText("0")));

            // 1. Dashboard -> CreateExpenseActivity via Intent
            onView(withId(R.id.btnCreateExpense)).perform(scrollTo(), click());
            onView(withId(R.id.etCreateName)).perform(scrollTo(), replaceText("Espresso Coffee"), closeSoftKeyboard());
            onView(withId(R.id.etCreateAmount)).perform(scrollTo(), replaceText("145.50"), closeSoftKeyboard());
            onView(withId(R.id.btnCreateSave)).perform(scrollTo(), click());
            pressBack();

            // 2. Dashboard onResume() reflects saved SQLite KPI totals
            onView(withId(R.id.tvKpiTotalCount)).check(matches(withText("1")));
            onView(withId(R.id.tvKpiTotalSpent)).check(matches(withText(containsString("145.50"))));

            // 3. Dashboard -> ReadExpensesActivity via Intent
            onView(withId(R.id.btnReadExpenses)).perform(scrollTo(), click());
            onView(withId(R.id.tvKpiTotalRecords)).check(matches(withText("Total: 1")));

            // 4. Floating Add Modal (+ Add) -> Save -> List & KPI refresh
            onView(withId(R.id.btnAddToolbar)).perform(click());
            onView(withId(R.id.etModalName)).inRoot(isDialog()).perform(replaceText("Bus Ticket"), closeSoftKeyboard());
            onView(withId(R.id.etModalAmount)).inRoot(isDialog()).perform(replaceText("45.00"), closeSoftKeyboard());
            onView(withId(R.id.btnModalSave)).inRoot(isDialog()).perform(click());
            onView(withId(R.id.tvKpiTotalRecords)).check(matches(withText("Total: 2")));

            // 5. Card <-> Table view toggle reveals sticky table header and restores Card view
            onView(withId(R.id.btnViewModeToggle)).perform(click());
            onView(withId(R.id.layoutTableHeader)).check(matches(isDisplayed()));
            onView(withId(R.id.btnViewModeToggle)).perform(click());
            onView(withId(R.id.layoutTableHeader)).check(matches(not(isDisplayed())));

            // 6. Debounced search (300ms) narrows results cleanly
            onView(withId(R.id.etSearch)).perform(replaceText("Bus"), closeSoftKeyboard());
            Thread.sleep(450L);
            onView(withId(R.id.tvKpiFilteredSpent)).check(matches(withText(containsString("45.00"))));

            // 7. Edit via Row/Card Edit icon -> Floating Edit Modal -> Save Changes
            onView(withId(R.id.btnCardEdit)).perform(click());
            onView(withId(R.id.etModalAmount)).inRoot(isDialog()).perform(replaceText("60.00"), closeSoftKeyboard());
            onView(withId(R.id.btnModalSave)).inRoot(isDialog()).perform(click());
            onView(withId(R.id.tvKpiFilteredSpent)).check(matches(withText(containsString("60.00"))));

            // 8. Delete via Row/Card Delete icon -> Floating Confirm Modal ("Yes")
            onView(withId(R.id.btnCardDelete)).perform(click());
            onView(withText(R.string.dialog_delete_prompt)).inRoot(isDialog()).check(matches(isDisplayed()));
            onView(withId(R.id.btnConfirmYes)).inRoot(isDialog()).perform(click());
            onView(withId(R.id.tvKpiTotalRecords)).check(matches(withText("Total: 1")));

            // Clear search to confirm Espresso Coffee remains
            onView(withId(R.id.btnClearSearch)).perform(click());
            onView(withText("Espresso Coffee")).check(matches(isDisplayed()));
            pressBack();

            // 9. Dashboard -> UpdateExpenseActivity via Spinner lookup
            onView(withId(R.id.btnUpdateExpense)).perform(scrollTo(), click());
            onView(withId(R.id.spinnerUpdateSelect)).perform(scrollTo(), click());
            onData(anything()).atPosition(1).perform(click());
            onView(withId(R.id.etUpdateName)).check(matches(withText("Espresso Coffee")));
            onView(withId(R.id.etUpdateAmount)).perform(scrollTo(), replaceText("200.00"), closeSoftKeyboard());
            onView(withId(R.id.btnUpdateSave)).perform(scrollTo(), click());
            pressBack();
            onView(withId(R.id.tvKpiTotalSpent)).check(matches(withText(containsString("200.00"))));
        }
    }

    @Test
    public void settingsActivity_savesPreferencesAndPreservesEditsOnDarkModeToggle() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            onView(withId(R.id.btnSettings)).perform(click());
            onView(withId(R.id.etPrefUsername)).perform(scrollTo(), replaceText("Marvin"), closeSoftKeyboard());
            onView(withId(R.id.etPrefBudget)).perform(scrollTo(), replaceText("15000.00"), closeSoftKeyboard());
            onView(withId(R.id.switchDarkMode)).perform(scrollTo(), click());
            onView(withId(R.id.etPrefUsername)).check(matches(withText("Marvin")));
            onView(withId(R.id.btnSaveSettings)).perform(scrollTo(), click());
            pressBack();

            onView(withId(R.id.tvWelcome)).check(matches(withText(containsString("Marvin"))));
            onView(withId(R.id.tvBudgetSummary)).check(matches(withText(containsString("15,000.00"))));
        }
    }
}

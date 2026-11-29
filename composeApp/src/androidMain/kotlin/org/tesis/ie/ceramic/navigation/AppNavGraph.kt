package org.tesis.ie.ceramic.navigation

import android.graphics.Bitmap
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import org.tesis.ie.ceramic.domain.CeramicClassifierFactory
import org.tesis.ie.ceramic.domain.models.ClassificationResult
import org.tesis.ie.ceramic.ui.analysis.AnalysisScreen
import org.tesis.ie.ceramic.ui.categories.ListCategoriesScreen
import org.tesis.ie.ceramic.ui.home.HomeScreen
import org.tesis.ie.ceramic.ui.home.WelcomeScreen
import org.tesis.ie.ceramic.ui.information.InformationScreen
import org.tesis.ie.ceramic.ui.investigation.InvestigationScreen
import org.tesis.ie.ceramic.ui.search.SearchScreen
import org.tesis.ie.ceramic.ui.result.ResultScreen

class AppNavGraph(
    private val classifierFactory: CeramicClassifierFactory
) : BaseNavGraph {

    sealed class Dest(val route: String) {

        data object Root : Dest("/home-root")

        data object Welcome : Dest("/welcome")

        data object Search : Dest("/search")

        data object Home : Dest("/home")

        data object Investigation : Dest("/investigation")

        data object Information : Dest("/information")

        data object ListCategories : Dest("/list-categories")

        data object Analysis : Dest("/analysis")

        data object Result : Dest("/result")

    }

    private var selectedBitmap: Bitmap? = null
    private var analysisResult: ClassificationResult? = null

    override fun build(
        navHostController: NavHostController,
        navGraphBuilder: NavGraphBuilder
    ) {

        navGraphBuilder.navigation(route = Dest.Root.route, startDestination = Dest.Home.route) {
            composable(route = Dest.Welcome.route){
                WelcomeScreen(
                    onHomeClick = {
                        navHostController.navigate(route = Dest.Home.route)
                    }
                )
            }

            composable(route = Dest.Search.route){
                SearchScreen(
                    onBackClick = {
                        navHostController.popBackStack()
                    },
                    onImageSelected = { bitmap ->
                        selectedBitmap = bitmap
                        navHostController.navigate(route = Dest.Analysis.route)
                    }
                )
            }

            composable(route = Dest.Home.route){
                HomeScreen(
                    onSearchClick = {
                        navHostController.navigate(route = Dest.Search.route)
                    },
                    onInvestigationClick = {
                        navHostController.navigate(route = Dest.Investigation.route)
                    },
                    onInformationClick = {
                        navHostController.navigate(route = Dest.Information.route)
                    },
                    onListCategoriesClick = {
                        navHostController.navigate(route = Dest.ListCategories.route)
                    }
                )
            }

            composable(route = Dest.Analysis.route) {
                selectedBitmap?.let { bitmap ->
                    AnalysisScreen(
                        bitmap = bitmap,
                        classifierFactory = classifierFactory,
                        onBackClick = { navHostController.popBackStack() },
                        onAnalysisComplete = { result ->
                            analysisResult = result
                            navHostController.navigate(Dest.Result.route) {
                                popUpTo(Dest.Home.route)
                            }
                        }
                    )
                }
            }

            composable(route = Dest.Result.route) {
                val result = analysisResult
                if (result != null) {
                    ResultScreen(
                        bitmap = selectedBitmap,
                        result = result,
                        onBackClick = { navHostController.popBackStack(Dest.Home.route, false) },
                        onMoreInfoClick = {
                            navHostController.navigate(Dest.ListCategories.route)
                        }
                    )
                }
            }

            composable(route = Dest.Investigation.route){
                InvestigationScreen(
                    onBackClick = {
                        navHostController.popBackStack()
                    }
                )
            }

            composable(route = Dest.Information.route){
                InformationScreen(
                    onBackClick = {
                        navHostController.popBackStack()
                    }
                )
            }

            composable(route = Dest.ListCategories.route){
                ListCategoriesScreen(
                    onBackClick = {
                        navHostController.popBackStack()
                    },
                    onClassifyClick = {
                        navHostController.navigate(route = Dest.Search.route)
                    }
                )
            }

        }
    }

}
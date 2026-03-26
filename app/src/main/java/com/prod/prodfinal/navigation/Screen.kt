package com.prod.prodfinal.navigation

sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Auth : Screen("auth")
    data object Debug : Screen("debug")
    data object Deck : Screen("deck")
    data object Match : Screen("match?fromTutorial={fromTutorial}") {
        fun createRoute(fromTutorial: Boolean = false): String = "match?fromTutorial=$fromTutorial"
    }
    data object MatchGame : Screen("match_game")
    data object Collection : Screen("collection")
    data object Profile : Screen("profile")
    data object CardDetail : Screen("card_detail/{cardId}") {
        fun createRoute(cardId: String): String = "card_detail/$cardId"
    }
    data object Result : Screen("result/{won}/{playerScore}/{enemyScore}") {
        fun createRoute(won: Boolean, playerScore: Int, enemyScore: Int): String =
            "result/$won/$playerScore/$enemyScore"
    }
    data object Progress : Screen("progress")
    data object Ecosystem : Screen("ecosystem")
    data object Friends : Screen("friends")
    data object FriendProfile : Screen("friend_profile/{userId}") {
        fun createRoute(userId: String): String = "friend_profile/$userId"
    }
    data object PlayerProfile : Screen("player_profile/{userId}?username={username}&rating={rating}&wins={wins}&losses={losses}&winRate={winRate}&rankTitle={rankTitle}") {
        fun createRoute(userId: String): String = "player_profile/$userId?username=&rating=0&wins=0&losses=0&winRate=0&rankTitle="
        fun createRoute(
            userId: String,
            username: String,
            rating: Int,
            wins: Int,
            losses: Int,
            winRate: Float,
            rankTitle: String
        ): String {
            val enc = { s: String -> java.net.URLEncoder.encode(s, "UTF-8") }
            return "player_profile/$userId?username=${enc(username)}&rating=$rating&wins=$wins&losses=$losses&winRate=$winRate&rankTitle=${enc(rankTitle)}"
        }
    }
    data object AdminPanel : Screen("admin_panel")
    data object Shop : Screen("shop")
    data object FriendlyMatch : Screen("friendly_match/{userId}") {
        fun createRoute(userId: String): String = "friendly_match/$userId"
    }
    data object Tutorial : Screen("tutorial?fromFirstLaunch={fromFirstLaunch}") {
        fun createRoute(fromFirstLaunch: Boolean = false): String = "tutorial?fromFirstLaunch=$fromFirstLaunch"
    }
    data object AppLogs : Screen("app_logs")
}

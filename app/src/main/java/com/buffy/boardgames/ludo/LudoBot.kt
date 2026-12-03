package com.buffy.boardgames.ludo

/**
 * Chooses a move for a computer player: capturing an opponent beats finishing a
 * token, which beats entering the home column, leaving the yard and simply moving
 * the furthest token.
 */
object LudoBot {

    fun choose(game: LudoGame, moves: List<LudoMove>): LudoMove {
        var best = moves[0]
        var bestScore = score(game, best)

        for (index in 1 until moves.size) {
            val move = moves[index]
            val value = score(game, move)
            if (value > bestScore) {
                best = move
                bestScore = value
            }
        }
        return best
    }

    private fun score(game: LudoGame, move: LudoMove): Int {
        var score = move.to

        if (move.to == LudoBoard.HOME_PROGRESS) {
            score += 100
        } else if (move.to > LudoBoard.LAST_TRACK) {
            score += 40
        }

        if (move.from == 0) score += 30
        if (enemiesAt(game, move.to) > 0) score += 60

        return score
    }

    private fun enemiesAt(game: LudoGame, progress: Int): Int {
        if (progress > LudoBoard.LAST_TRACK) return 0

        val cell = LudoBoard.trackIndex(game.current, progress)
        var count = 0

        for (player in 0 until game.playerCount) {
            if (player == game.current) continue
            for (token in 0 until LudoBoard.TOKENS) {
                val value = game.progress[player][token]
                if (value < 1 || value > LudoBoard.LAST_TRACK) continue
                if (LudoBoard.trackIndex(player, value) == cell) count++
            }
        }
        return count
    }
}

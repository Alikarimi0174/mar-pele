package com.buffy.boardgames.ludo

/**
 * Chooses a move for a computer player by scoring each legal move and picking the
 * one with the highest score (ties keep the first move in the list).
 *
 * Score for a move:
 *   - base: the move's destination progress (so a further token is preferred),
 *   - +100 when the token lands in the centre and finishes,
 *   - +40 when the token enters its home column,
 *   - +30 when the token leaves the yard (a 6),
 *   - +60 when the destination holds at least one opponent token (a capture).
 *
 * These bonuses are additive, so the documented "priority" is a tendency, not a
 * strict order: finishing (base 57 + 100) always outranks a capture, and a capture
 * only outranks the home column when it is far enough along the track.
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

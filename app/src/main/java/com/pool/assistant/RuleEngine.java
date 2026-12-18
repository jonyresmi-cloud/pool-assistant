package com.pool.assistant;

public class RuleEngine {

    public enum BallType {
        CUE_BALL,
        OWN_BALL,
        OPPONENT_BALL,
        BLACK_8
    }

    public enum Result {
        LEGAL,
        CUE_BALL_SCRATCH,
        BLACK_BALL_TOO_EARLY
    }

    public static Result checkPocket(
            BallType ball,
            int remainingOwnBalls
    ) {
        if (ball == BallType.CUE_BALL) {
            return Result.CUE_BALL_SCRATCH;
        }

        if (remainingOwnBalls < 0) {
            throw new IllegalArgumentException(
                "Remaining balls cannot be negative"
            );
        }

        if (ball == BallType.BLACK_8 &&
                remainingOwnBalls > 0) {
            return Result.BLACK_BALL_TOO_EARLY;
        }

        return Result.LEGAL;
    }
}

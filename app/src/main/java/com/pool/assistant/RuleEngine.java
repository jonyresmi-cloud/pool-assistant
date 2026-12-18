package com.pool.assistant;

public class RuleEngine {

    public enum BallType {
        CUE_BALL,
        OWN_BALL,
        OPPONENT_BALL,
        BLACK_8
    }

    public enum PlayerGroup {
        UNASSIGNED,
        SOLIDS,
        STRIPES
    }

    public enum Result {
        LEGAL,
        CUE_BALL_SCRATCH,
        BLACK_BALL_TOO_EARLY
    }

    // Topun dəliyə düşməsinin qanuniliyini yoxlayır.
    public static Result checkPocket(
            BallType ball,
            int remainingOwnBalls) {

        if (ball == null) {
            throw new IllegalArgumentException("Ball type cannot be null");
        }

        if (remainingOwnBalls < 0) {
            throw new IllegalArgumentException(
                "Remaining balls cannot be negative"
            );
        }

        if (ball == BallType.CUE_BALL) {
            return Result.CUE_BALL_SCRATCH;
        }

        if (ball == BallType.BLACK_8 &&
                remainingOwnBalls > 0) {
            return Result.BLACK_BALL_TOO_EARLY;
        }

        return Result.LEGAL;
    }

    // İlk qanuni salınan topa əsasən oyunçu qrupunu təyin edir.
    public static PlayerGroup assignGroup(
            PlayerGroup currentGroup,
            BallType pocketedBall) {

        if (currentGroup == null || pocketedBall == null) {
            throw new IllegalArgumentException("Invalid group data");
        }

        if (currentGroup != PlayerGroup.UNASSIGNED) {
            return currentGroup;
        }

        if (pocketedBall == BallType.OWN_BALL) {
            return PlayerGroup.SOLIDS;
        }

        if (pocketedBall == BallType.OPPONENT_BALL) {
            return PlayerGroup.STRIPES;
        }

        return PlayerGroup.UNASSIGNED;
    }

    // Qara 8 topun salınmasına icazə verilib-verilmədiyini yoxlayır.
    public static boolean canPocketBlackBall(
            int remainingOwnBalls) {

        if (remainingOwnBalls < 0) {
            throw new IllegalArgumentException(
                "Remaining balls cannot be negative"
            );
        }

        return remainingOwnBalls == 0;
    }
}

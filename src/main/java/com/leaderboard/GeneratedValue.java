package com.leaderboard;

public @interface GeneratedValue {

    GenerationType strategy() default GenerationType.AUTO;

}

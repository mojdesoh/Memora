package com.mojdesoh.memora.data

import java.time.Duration

enum class Rating(val label: String, val interval: Duration) {
    EASY("Easy", Duration.ofDays(4)),
    OK("Ok", Duration.ofMinutes(10)),
    DIFFICULT("Difficult", Duration.ofMinutes(6)),
    MONSTER("Monster", Duration.ofMinutes(1))
}

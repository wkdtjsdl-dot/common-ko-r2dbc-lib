package com.idrsys.common.kor2dbc.vo

enum class YNEnum {
    Y, N;

    // Boolean 호환성
    operator fun invoke(): Boolean = this == Y
    val isYes: Boolean get() = this == Y

    // 논리 연산
    operator fun not(): YNEnum = if (this == Y) N else Y
    infix fun and(other: YNEnum): YNEnum = YNEnum.from(this() && other())
    infix fun or(other: YNEnum): YNEnum = YNEnum.from(this() || other())

    // 표시용
    fun toDisplayText(): String = if (this == Y) "활성" else "비활성"

    companion object {
        fun from(value: Boolean): YNEnum = if (value) Y else N
        fun from(value: String): YNEnum = when(value.uppercase()) {
            "Y", "YES", "TRUE", "1" -> Y
            else -> N
        }
    }
}

// Boolean 확장 함수
fun Boolean.toYN(): YNEnum = YNEnum.from(this)

// Collection 확장
fun Collection<YNEnum>.allY(): Boolean = all { it == YNEnum.Y }
fun Collection<YNEnum>.anyY(): Boolean = any { it == YNEnum.Y }


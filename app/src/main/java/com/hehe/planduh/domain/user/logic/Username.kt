package com.hehe.planduh.domain.user.logic

/** Longest username an account can have. */
const val MAX_USERNAME_LENGTH = 30

private val WHITESPACE = Regex("\\s+")

/** Trims a typed username and turns every run of whitespace into one space. */
fun cleanUsername(raw: String): String = raw.trim().replace(WHITESPACE, " ")

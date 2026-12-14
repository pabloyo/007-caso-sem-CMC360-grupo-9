package com.example.rackify.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.rackify.ui.components.ItemDecision

object DecisionStore {
    private const val PREF_NAME = "rackify_decisions"

    private fun preferences(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    private fun key(rackId: Int) = "rack_$rackId"

    fun load(context: Context, rackId: Int): Map<String, ItemDecision> {
        val raw = preferences(context).getString(key(rackId), null) ?: return emptyMap()
        return raw.split(";").mapNotNull { part ->
            val pieces = part.split("=")
            val decision = pieces.getOrNull(1)?.let { runCatching { ItemDecision.valueOf(it) }.getOrNull() }
            if (pieces.size == 2 && decision != null) pieces[0] to decision else null
        }.toMap()
    }

    fun save(context: Context, rackId: Int, decisions: Map<String, ItemDecision>) {
        val raw = decisions.entries.joinToString(";") { "${it.key}=${it.value.name}" }
        preferences(context).edit().putString(key(rackId), raw).apply()
    }

    fun clear(context: Context, rackId: Int) {
        preferences(context).edit().remove(key(rackId)).apply()
    }
}

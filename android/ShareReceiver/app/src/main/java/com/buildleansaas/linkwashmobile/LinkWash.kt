package com.buildleansaas.linkwashmobile

import java.net.URI
import java.net.URLDecoder

// Kotlin port of src/clean.js. Keep the rules in sync: every case in test/clean.test.js must hold here too.
object LinkWash {
    private val GLOBAL_PARAMS = setOf(
        "fbclid", "gclid", "gclsrc", "dclid", "gbraid", "wbraid", "msclkid", "yclid",
        "twclid", "ttclid", "li_fat_id", "epik", "rdt_cid", "irclickid", "srsltid",
        "mc_cid", "mc_eid", "_hsenc", "_hsmi", "__hssc", "__hstc", "__hsfp", "hsctatracking",
        "mkt_tok", "igshid", "igsh", "_ga", "_gl", "vero_id", "vero_conv", "oly_anon_id",
        "oly_enc_id", "rb_clickid", "s_cid", "wickedid", "ref_src", "ref_url",
        "cmpid", "sc_cid", "trkcampaign"
    )
    private val GLOBAL_PREFIXES = listOf("utm_", "pk_", "mtm_", "hsa_", "pf_rd_", "pd_rd_")

    private class SiteRule(
        val hosts: List<String>,
        val strip: List<String> = emptyList(),
        val keep: List<String>? = null,
        val path: Regex? = null
    )

    private val SITES = listOf(
        SiteRule(listOf("x.com", "twitter.com"), keep = emptyList(), path = Regex("^/[^/]+/status/")),
        SiteRule(listOf("x.com", "twitter.com"), strip = listOf("s", "t", "a")),
        SiteRule(listOf("youtube.com", "youtu.be"), strip = listOf("si", "feature", "pp", "ab_channel", "embeds_referring_euri", "embeds_referring_origin", "embeds_euri", "embeds_origin", "source_ve_path", "kw", "app")),
        SiteRule(listOf("open.spotify.com"), strip = listOf("si", "nd", "dl_branch", "_branch_match_id", "_branch_referrer")),
        SiteRule(listOf("music.apple.com", "podcasts.apple.com"), strip = listOf("ls", "uo", "at", "ct", "itsct", "itscg")),
        SiteRule(listOf("instagram.com"), strip = listOf("img_index_utm", "ig_rid", "ig_mid")),
        SiteRule(listOf("tiktok.com"), strip = listOf("_r", "_t", "is_from_webapp", "sender_device", "sender_web_id", "share_app_id", "share_item_id", "share_link_id", "social_sharing", "tt_from", "u_code", "timestamp", "user_id", "sec_user_id", "checksum", "preview_pb", "web_id", "enter_from", "refer", "lang")),
        SiteRule(listOf("reddit.com"), strip = listOf("share_id", "rdt", "ref", "ref_source", "ref_campaign", "\$deep_link", "correlation_id", "post_fullname", "post_index")),
        SiteRule(listOf("linkedin.com"), strip = listOf("lipi", "licu", "originalsubdomain", "rcm", "refid", "midtoken", "midsig", "eid", "otptoken", "trk", "trkemail", "lgtrk", "trackingid", "uid")),
        SiteRule(listOf("facebook.com"), strip = listOf("mibextid", "rdid", "__cft__", "__tn__", "comment_tracking", "hc_ref", "fref", "ref", "sfnsn", "extid", "paipv")),
        SiteRule(listOf("threads.net", "threads.com"), strip = listOf("xmt", "slof")),
        SiteRule(listOf("google.com"), strip = listOf("ved", "ei", "sa", "usg", "oq", "gs_lcrp", "gs_lp", "sclient", "sxsrf", "sourceid", "uact", "bih", "biw", "rlz", "aqs", "iflsig", "sca_esv", "sca_upv", "client", "dpr", "fbs", "source", "ie", "cd", "cad"), path = Regex("^/(search|url)")),
        SiteRule(listOf("bing.com"), strip = listOf("form", "qs", "pq", "sc", "sk", "cvid", "ghsh", "ghacc", "ghpl", "ghc")),
        SiteRule(listOf("ebay.com"), strip = listOf("_trkparms", "_trksid", "amdata", "hash", "mkevt", "mkcid", "mkrid", "campid", "toolid", "customid", "_from", "_skw")),
        SiteRule(listOf("aliexpress.com"), strip = listOf("spm", "scm", "pvid", "algo_pvid", "algo_exp_id", "btsid", "ws_ab_test", "aff_fcid", "aff_fsk", "aff_platform", "sk", "aff_trace_key", "terminal_id", "afsmartredirect", "gatewayadapt")),
        SiteRule(listOf("medium.com"), strip = listOf("source")),
        SiteRule(listOf("substack.com"), strip = listOf("r", "showWelcome", "triedRedirect", "triedredirect", "publication_id", "post_id", "isFreemail")),
    )

    private val AMAZON_HOST = Regex("""(^|\.)amazon\.(com|ca|com\.mx|com\.br|co\.uk|de|fr|it|es|nl|se|pl|com\.be|ie|in|co\.jp|com\.au|sg|ae|sa|eg|com\.tr)$""")
    private val AMAZON_PRODUCT = Regex("""/(?:dp|gp/product|gp/aw/d)/([A-Z0-9]{10})(?=[/?#]|$)""", RegexOption.IGNORE_CASE)
    private val AMAZON_STRIP = listOf("ref", "ref_", "tag", "linkcode", "linkid", "camp", "creative", "creativeasin", "ascsubtag", "qid", "sr", "crid", "sprefix", "dib", "dib_tag", "psc", "th", "smid", "content-id", "social_share", "starsleft", "pd_rd_w", "pd_rd_wg", "pd_rd_r", "pd_rd_i", "_encoding", "dchild", "spia", "sp_csd", "spla")

    private val HTTP_URL = Regex("""^https?://\S+$""", RegexOption.IGNORE_CASE)
    private val FRAGMENT_PAIRS = Regex("""^#[^#&=?/]+=[^#&]*(&[^#&=?/]+=[^#&]*)*$""")
    private val UTM_IN_FRAGMENT = Regex("""[#&]utm_""", RegexOption.IGNORE_CASE)

    private fun hostMatches(host: String, hosts: List<String>): Boolean =
        hosts.any { host == it || host.endsWith(".$it") }

    private fun paramName(part: String): String {
        val name = part.substringBefore("=")
        return try {
            URLDecoder.decode(name.replace("+", " "), "UTF-8")
        } catch (e: IllegalArgumentException) {
            name
        }
    }

    private fun isTracking(name: String, extra: Set<String>): Boolean {
        val n = name.lowercase()
        if (GLOBAL_PARAMS.contains(n) || extra.contains(n)) return true
        return GLOBAL_PREFIXES.any { n.startsWith(it) }
    }

    // Returns the cleaned URL, or the input unchanged when nothing needs removing.
    fun cleanUrl(input: String): String {
        val raw = input.trim()
        if (!HTTP_URL.matches(raw)) return input

        // java.net.URI is stricter than the JS URL parser; anything it rejects is left untouched.
        val uri = try { URI(raw) } catch (e: Exception) { return input }
        val host = (uri.host ?: return input).lowercase()
        val path = uri.rawPath ?: ""

        // Amazon product pages: keep only /dp/ASIN.
        if (AMAZON_HOST.containsMatchIn(host)) {
            val m = AMAZON_PRODUCT.find(path)
            if (m != null) {
                val hashAt = raw.indexOf('#')
                val fragment = if (hashAt == -1) "" else raw.substring(hashAt)
                val clean = "${uri.scheme}://${uri.rawAuthority}/dp/${m.groupValues[1].uppercase()}$fragment"
                return if (clean == raw) input else clean
            }
        }

        val extra = HashSet<String>()
        var keep: Set<String>? = null
        if (AMAZON_HOST.containsMatchIn(host)) extra.addAll(AMAZON_STRIP)
        for (rule in SITES) {
            if (!hostMatches(host, rule.hosts)) continue
            if (rule.path != null && !rule.path.containsMatchIn(path)) continue
            val ruleKeep = rule.keep
            if (ruleKeep != null) {
                keep = ruleKeep.map { it.lowercase() }.toSet()
                break
            }
            rule.strip.forEach { extra.add(it.lowercase()) }
        }
        val keepSet = keep
        fun drop(name: String): Boolean =
            if (keepSet != null) !keepSet.contains(name.lowercase()) else isTracking(name, extra)

        // Edit the raw text, not a re-serialized URL, so every kept byte stays exactly as it was.
        val hashAt = raw.indexOf('#')
        val beforeHash = if (hashAt == -1) raw else raw.substring(0, hashAt)
        var hash = if (hashAt == -1) "" else raw.substring(hashAt)
        val queryAt = beforeHash.indexOf('?')
        val base = if (queryAt == -1) beforeHash else beforeHash.substring(0, queryAt)
        val query: String? = if (queryAt == -1) null else beforeHash.substring(queryAt + 1)

        var changed = false
        var newQuery = query
        if (query != null) {
            val parts = query.split("&")
            // Empty segments (a=1&&b=2, a trailing &) are kept as they are.
            val kept = parts.filter { it == "" || !drop(paramName(it)) }
            if (kept.size != parts.size) {
                changed = true
                newQuery = if (kept.all { it == "" }) "" else kept.joinToString("&")
            }
        }

        // Trackers in the fragment (#utm_source=...), only when the whole fragment is key=value pairs.
        if (FRAGMENT_PAIRS.containsMatchIn(hash) && UTM_IN_FRAGMENT.containsMatchIn(hash)) {
            val kept = hash.substring(1).split("&").filter { !isTracking(paramName(it), extra) }
            hash = if (kept.isNotEmpty()) "#" + kept.joinToString("&") else ""
            changed = true
        }

        if (!changed) return input
        val out = base + (if (!newQuery.isNullOrEmpty()) "?$newQuery" else "") + hash
        return if (out == raw) input else out
    }

    // True when the text is a single link (what someone shares from an app).
    fun isSingleUrl(text: String): Boolean = HTTP_URL.matches(text.trim())
}

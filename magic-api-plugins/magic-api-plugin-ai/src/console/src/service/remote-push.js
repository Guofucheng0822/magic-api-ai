/**
 * Client-side helpers for AI remote push against magic-api.push.allowed-hosts.
 */

export function hostFromTarget(target) {
    try {
        const url = new URL(String(target || '').trim())
        return (url.hostname || '').toLowerCase()
    } catch (e) {
        return ''
    }
}

export function isHostAllowed(target, allowedHosts) {
    const host = hostFromTarget(target)
    if (!host) {
        return false
    }
    const list = Array.isArray(allowedHosts) ? allowedHosts : []
    return list.some((h) => String(h || '').trim().toLowerCase() === host)
}

export function buildSuggestedTarget(host, pushPath, httpsOnly) {
    const h = String(host || '').trim().toLowerCase()
    if (!h) {
        return ''
    }
    let path = String(pushPath || '/_magic-api-sync').trim() || '/_magic-api-sync'
    if (!path.startsWith('/')) {
        path = '/' + path
    }
    if (path.length > 1 && path.endsWith('/')) {
        path = path.slice(0, -1)
    }
    const scheme = httpsOnly === false ? 'http' : 'https'
    return scheme + '://' + h + path
}

export function notAllowlistedMessage() {
    return '推送目标不在允许列表中（请配置 magic-api.push.allowed-hosts）'
}

export function emptyAllowlistMessage() {
    return '未配置 magic-api.push.allowed-hosts，出站推送已禁用'
}

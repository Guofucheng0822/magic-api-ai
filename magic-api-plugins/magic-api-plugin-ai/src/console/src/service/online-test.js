import { getRuntime } from './runtime.js'

/**
 * Join group path + api path the same way magic-api registers mappings
 * (prefix is applied via constants.SERVER_URL as axios baseURL).
 */
export function joinRequestPath(groupPath, apiPath) {
    return ('/' + (groupPath || '') + '/' + (apiPath || '')).replace(/\/+/g, '/') || '/'
}

/**
 * Issue a real HTTP call to magic-api.prefix + group/api path with Magic-Request-* debug headers.
 * Mirrors the editor API "Run" / task doTest pattern.
 */
export function runApiOnlineTest({ id, method, relativePath, params }) {
    const { request, constants, bus, Message } = getRuntime()
    if (!request || !constants) {
        return Promise.reject(new Error('在线测试未就绪：缺少 request/constants'))
    }
    const headers = {}
    headers[constants.HEADER_REQUEST_CLIENT_ID] = constants.CLIENT_ID
    headers[constants.HEADER_REQUEST_SCRIPT_ID] = id
    headers[constants.HEADER_MAGIC_TOKEN] = constants.HEADER_MAGIC_TOKEN_VALUE
    headers[constants.HEADER_REQUEST_BREAKPOINTS] = ''

    const verb = (method || 'GET').toUpperCase()
    const values = params || {}
    const config = {
        baseURL: constants.SERVER_URL,
        url: relativePath,
        method: verb,
        headers,
        withCredentials: true,
        responseType: 'json',
        validateStatus: () => true
    }
    // Match editor Run: non-POST (or POST with body) → query params; plain POST → form body
    if (verb === 'POST') {
        config.headers['Content-Type'] = 'application/x-www-form-urlencoded'
        config.data = values
    } else {
        config.params = values
    }
    if (bus && Message && Message.SWITCH_TOOLBAR) {
        bus.$emit(Message.SWITCH_TOOLBAR, 'log')
    }
    return request.execute(config)
}

export function displayUrl(relativePath) {
    const { constants } = getRuntime()
    const base = (constants && constants.SERVER_URL) ? String(constants.SERVER_URL).replace(/\/+$/, '') : ''
    const path = relativePath || ''
    return base + (path.startsWith('/') ? path : '/' + path)
}

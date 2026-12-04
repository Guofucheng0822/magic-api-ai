/**
 * Plugin host injects bus/request/modal as Vue props, but constants/Message
 * only arrive via the plugin entry opt — keep them here for the dialog.
 */
let runtime = {
    constants: null,
    Message: null,
    bus: null,
    request: null
}

export function setRuntime(partial) {
    runtime = { ...runtime, ...partial }
}

export function getRuntime() {
    return runtime
}

var __vite_style__ = document.createElement("style");
__vite_style__.innerHTML = "\n.magic-ai-panel[data-v-5d1323ee] {\n    position: absolute;\n    top: var(--magic-header-height);\n    right: 0;\n    bottom: 0;\n    width: 420px;\n    display: flex;\n    flex-direction: column;\n    background: var(--main-background-color);\n    border-left: 1px solid var(--main-border-color);\n    z-index: 100;\n    box-shadow: -4px 0 16px rgba(0, 0, 0, 0.08);\n    animation: slideInRight-5d1323ee 0.2s ease-out;\n}\n.magic-ai-panel--window[data-v-5d1323ee] {\n    top: 0;\n    right: 0;\n    left: 0;\n    width: auto;\n    border-left: none;\n    box-shadow: none;\n    animation: none;\n}\n.magic-ai-resize[data-v-5d1323ee] {\n    position: absolute;\n    left: 0;\n    top: 0;\n    bottom: 0;\n    width: 6px;\n    cursor: ew-resize;\n    z-index: 6;\n}\n.magic-ai-resize[data-v-5d1323ee]:hover {\n    background: rgba(91, 126, 229, 0.45);\n}\n@keyframes slideInRight-5d1323ee {\nfrom { transform: translateX(20px); opacity: 0;\n}\nto { transform: translateX(0); opacity: 1;\n}\n}\n\n/* Header */\n.magic-ai-panel-header[data-v-5d1323ee] {\n    height: 44px;\n    padding: 0 14px;\n    display: flex;\n    align-items: center;\n    justify-content: space-between;\n    border-bottom: 1px solid var(--main-border-color);\n    background: var(--main-background-color);\n    flex-shrink: 0;\n}\n.magic-ai-header-left[data-v-5d1323ee] {\n    display: flex;\n    align-items: center;\n    gap: 8px;\n    min-width: 0;\n}\n.magic-ai-header-actions[data-v-5d1323ee] {\n    display: flex;\n    align-items: center;\n    gap: 6px;\n    flex-shrink: 0;\n}\n.magic-ai-header-btn[data-v-5d1323ee] {\n    border: 1px solid var(--main-border-color);\n    background: transparent;\n    color: var(--main-color);\n    border-radius: 6px;\n    padding: 2px 8px;\n    font-size: 12px;\n    cursor: pointer;\n    font-family: inherit;\n}\n.magic-ai-header-btn[data-v-5d1323ee]:hover {\n    background: var(--select-option-hover-background-color);\n}\n.magic-ai-create-mask[data-v-5d1323ee] {\n    position: absolute;\n    inset: 44px 0 0 0;\n    background: rgba(0, 0, 0, 0.35);\n    z-index: 5;\n    display: flex;\n    align-items: flex-start;\n    justify-content: center;\n    padding-top: 36px;\n}\n.magic-ai-create[data-v-5d1323ee] {\n    width: 300px;\n    background: var(--main-background-color);\n    color: var(--main-color);\n    border: 1px solid var(--main-border-color);\n    border-radius: 8px;\n    padding: 14px;\n    display: flex;\n    flex-direction: column;\n    gap: 6px;\n}\n.magic-ai-create--test[data-v-5d1323ee] {\n    width: 340px;\n    max-height: calc(100% - 48px);\n    overflow: auto;\n}\n.magic-ai-create-path[data-v-5d1323ee] {\n    font-family: ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, monospace;\n    font-size: 11px !important;\n}\n.magic-ai-test-param[data-v-5d1323ee] {\n    display: flex;\n    align-items: center;\n    gap: 8px;\n}\n.magic-ai-test-param-name[data-v-5d1323ee] {\n    flex: 0 0 72px;\n    font-size: 12px;\n    opacity: 0.85;\n    overflow: hidden;\n    text-overflow: ellipsis;\n}\n.magic-ai-test-param input[data-v-5d1323ee] {\n    flex: 1;\n}\n.magic-ai-test-status[data-v-5d1323ee] {\n    font-size: 12px;\n    margin-top: 4px;\n}\n.magic-ai-test-status--error[data-v-5d1323ee] {\n    color: #c0392b;\n}\n.magic-ai-test-response[data-v-5d1323ee] {\n    margin: 4px 0 0;\n    max-height: 180px;\n    overflow: auto;\n    padding: 8px;\n    border: 1px solid var(--main-border-color);\n    border-radius: 6px;\n    background: var(--main-background-color);\n    font-size: 11px;\n    line-height: 1.45;\n    white-space: pre-wrap;\n    word-break: break-word;\n    font-family: ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, monospace;\n}\n.magic-ai-create-title[data-v-5d1323ee] {\n    font-size: 14px;\n    font-weight: 600;\n    margin-bottom: 4px;\n}\n.magic-ai-create label[data-v-5d1323ee] {\n    font-size: 12px;\n}\n.magic-ai-create input[data-v-5d1323ee],\n.magic-ai-create select[data-v-5d1323ee] {\n    height: 30px;\n    border: 1px solid var(--main-border-color);\n    border-radius: 6px;\n    background: var(--main-background-color);\n    color: var(--main-color);\n    padding: 0 8px;\n    font-size: 12px;\n    font-family: inherit;\n}\n.magic-ai-create-hint[data-v-5d1323ee] {\n    font-size: 11px;\n    line-height: 1.5;\n    opacity: 0.75;\n}\n.magic-ai-create-actions[data-v-5d1323ee] {\n    display: flex;\n    justify-content: flex-end;\n    gap: 8px;\n    margin-top: 6px;\n}\n.magic-ai-create-save[data-v-5d1323ee],\n.magic-ai-create-cancel[data-v-5d1323ee] {\n    border-radius: 6px;\n    padding: 4px 12px;\n    font-size: 12px;\n    cursor: pointer;\n    font-family: inherit;\n}\n.magic-ai-create-save[data-v-5d1323ee] {\n    border: none;\n    background: #5b7ee5;\n    color: #fff;\n}\n.magic-ai-create-save[data-v-5d1323ee]:disabled {\n    opacity: 0.6;\n    cursor: default;\n}\n.magic-ai-create-cancel[data-v-5d1323ee] {\n    border: 1px solid var(--main-border-color);\n    background: transparent;\n    color: var(--main-color);\n}\n.magic-ai-history[data-v-5d1323ee] {\n    max-height: 180px;\n    overflow: auto;\n    border-bottom: 1px solid var(--main-border-color);\n    background: var(--main-background-color);\n}\n.magic-ai-history-empty[data-v-5d1323ee] {\n    padding: 8px 14px;\n    color: var(--main-color);\n    font-size: 12px;\n}\n.magic-ai-history-item[data-v-5d1323ee] {\n    display: flex;\n    align-items: center;\n    padding: 2px 8px;\n}\n.magic-ai-history-item[data-v-5d1323ee]:hover {\n    background: var(--select-option-hover-background-color);\n}\n.magic-ai-history-title[data-v-5d1323ee],\n.magic-ai-history-input[data-v-5d1323ee] {\n    flex: 1;\n    min-width: 0;\n    text-align: left;\n    padding: 4px 8px;\n    border: none;\n    background: transparent;\n    color: var(--main-color);\n    font-size: 12px;\n    font-family: inherit;\n}\n.magic-ai-history-title[data-v-5d1323ee] {\n    cursor: pointer;\n    overflow: hidden;\n    text-overflow: ellipsis;\n    white-space: nowrap;\n}\n.magic-ai-history-input[data-v-5d1323ee] {\n    border: 1px solid var(--main-border-color);\n    border-radius: 4px;\n    background: var(--input-background-color, #fff);\n}\n.magic-ai-history-menu[data-v-5d1323ee] {\n    position: fixed;\n    z-index: 300;\n    min-width: 96px;\n    padding: 4px 0;\n    border: 1px solid var(--main-border-color);\n    border-radius: 4px;\n    background: var(--main-background-color);\n    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.12);\n}\n.magic-ai-history-menu button[data-v-5d1323ee] {\n    display: block;\n    width: 100%;\n    padding: 6px 12px;\n    border: none;\n    background: transparent;\n    color: var(--main-color);\n    font-size: 12px;\n    text-align: left;\n    cursor: pointer;\n    font-family: inherit;\n}\n.magic-ai-history-menu button[data-v-5d1323ee]:hover {\n    background: var(--select-option-hover-background-color);\n}\n.magic-ai-history-menu-danger[data-v-5d1323ee] {\n    color: #d64545;\n}\n.magic-ai-header-icon[data-v-5d1323ee] {\n    display: flex;\n    align-items: center;\n    justify-content: center;\n    width: 28px;\n    height: 28px;\n    border-radius: 8px;\n    background: linear-gradient(135deg, #5b7ee5 0%, #4da6e8 100%);\n    color: #fff;\n}\n.magic-ai-header-title[data-v-5d1323ee] {\n    font-size: 13px;\n    font-weight: 600;\n    color: var(--main-color);\n    letter-spacing: 0.3px;\n}\n.magic-ai-close[data-v-5d1323ee] {\n    cursor: pointer;\n    display: flex;\n    align-items: center;\n    justify-content: center;\n    width: 28px;\n    height: 28px;\n    border-radius: 6px;\n    opacity: 0.5;\n    transition: all 0.15s;\n}\n.magic-ai-close[data-v-5d1323ee]:hover {\n    opacity: 1;\n    background: var(--select-option-hover-background-color);\n}\n.magic-ai-close[data-v-5d1323ee] .magic-icon {\n    width: 14px;\n    height: 14px;\n}\n\n/* Container */\n.magic-ai-container[data-v-5d1323ee] {\n    display: flex;\n    flex-direction: column;\n    flex: 1;\n    min-height: 0;\n}\n\n/* Messages area */\n.magic-ai-messages[data-v-5d1323ee] {\n    flex: 1;\n    overflow-x: hidden;\n    overflow-y: auto;\n    padding: 16px;\n    display: flex;\n    flex-direction: column;\n    gap: 16px;\n    min-height: 0;\n}\n.magic-ai-messages[data-v-5d1323ee]::-webkit-scrollbar {\n    width: 5px;\n}\n.magic-ai-messages[data-v-5d1323ee]::-webkit-scrollbar-thumb {\n    background: var(--main-border-color);\n    border-radius: 3px;\n}\n.magic-ai-messages[data-v-5d1323ee]::-webkit-scrollbar-track {\n    background: transparent;\n}\n\n/* Welcome */\n.magic-ai-welcome[data-v-5d1323ee] {\n    display: flex;\n    flex-direction: column;\n    align-items: center;\n    justify-content: center;\n    height: 100%;\n    padding: 20px;\n}\n.magic-ai-welcome-icon-wrap[data-v-5d1323ee] {\n    margin-bottom: 16px;\n}\n.magic-ai-welcome-title[data-v-5d1323ee] {\n    font-size: 17px;\n    font-weight: 600;\n    color: var(--main-color);\n    margin-bottom: 6px;\n}\n.magic-ai-welcome-desc[data-v-5d1323ee] {\n    font-size: 12px;\n    color: var(--empty-color);\n    margin-bottom: 24px;\n    text-align: center;\n    line-height: 1.5;\n    max-width: 280px;\n}\n.magic-ai-suggestions[data-v-5d1323ee] {\n    display: flex;\n    flex-direction: column;\n    gap: 6px;\n    width: 100%;\n    max-width: 360px;\n}\n.magic-ai-suggestion[data-v-5d1323ee] {\n    padding: 10px 14px;\n    border: 1px solid var(--main-border-color);\n    border-radius: 8px;\n    cursor: pointer;\n    font-size: 12px;\n    color: var(--main-color);\n    transition: all 0.15s ease;\n    text-align: left;\n    display: flex;\n    align-items: center;\n    gap: 8px;\n    line-height: 1.4;\n}\n.magic-ai-suggestion-icon[data-v-5d1323ee] {\n    display: flex;\n    align-items: center;\n    flex-shrink: 0;\n    opacity: 0.4;\n    transition: all 0.15s;\n}\n.magic-ai-suggestion[data-v-5d1323ee]:hover {\n    background: var(--select-option-hover-background-color);\n    border-color: #5b7ee5;\n    transform: translateX(2px);\n}\n.magic-ai-suggestion:hover .magic-ai-suggestion-icon[data-v-5d1323ee] {\n    opacity: 0.8;\n    color: #5b7ee5;\n}\n\n/* Messages */\n.magic-ai-message[data-v-5d1323ee] {\n    display: flex;\n    gap: 10px;\n    align-items: flex-start;\n    max-width: 100%;\n    min-width: 0;\n    animation: fadeInMsg-5d1323ee 0.2s ease-out;\n}\n@keyframes fadeInMsg-5d1323ee {\nfrom { opacity: 0; transform: translateY(6px);\n}\nto { opacity: 1; transform: translateY(0);\n}\n}\n.magic-ai-message--user[data-v-5d1323ee] {\n    flex-direction: row-reverse;\n}\n.magic-ai-message-avatar[data-v-5d1323ee] {\n    width: 30px;\n    height: 30px;\n    border-radius: 10px;\n    display: flex;\n    align-items: center;\n    justify-content: center;\n    font-size: 11px;\n    font-weight: bold;\n    flex-shrink: 0;\n}\n.magic-ai-message--user .magic-ai-message-avatar[data-v-5d1323ee] {\n    background: #5b7ee5;\n    color: #fff;\n}\n.magic-ai-message--assistant .magic-ai-message-avatar[data-v-5d1323ee] {\n    background: linear-gradient(135deg, #5b7ee5 0%, #4da6e8 100%);\n    color: #fff;\n}\n.magic-ai-message-body[data-v-5d1323ee] {\n    max-width: 82%;\n    min-width: 0;\n}\n.magic-ai-message-body--result[data-v-5d1323ee] {\n    flex: 1;\n    max-width: calc(100% - 36px);\n}\n.magic-ai-message-content[data-v-5d1323ee] {\n    padding: 10px 14px;\n    border-radius: 12px;\n    font-size: 13px;\n    line-height: 1.65;\n    color: var(--main-color);\n    background: var(--select-option-hover-background-color);\n    word-break: break-word;\n}\n.magic-ai-message--user .magic-ai-message-content[data-v-5d1323ee] {\n    background: var(--select-option-hover-background-color);\n    color: var(--main-color);\n    border-radius: 12px 4px 12px 12px;\n}\n.magic-ai-message--assistant .magic-ai-message-content[data-v-5d1323ee] {\n    border-radius: 4px 12px 12px 12px;\n}\n\n/* Code action buttons */\n.magic-ai-code-actions[data-v-5d1323ee] {\n    display: flex;\n    gap: 6px;\n    margin-top: 8px;\n    flex-wrap: wrap;\n}\n.magic-ai-btn[data-v-5d1323ee] {\n    padding: 4px 10px;\n    border-radius: 6px;\n    font-size: 11px;\n    cursor: pointer;\n    border: none;\n    transition: all 0.15s;\n    display: flex;\n    align-items: center;\n    gap: 4px;\n    font-family: inherit;\n}\n.magic-ai-btn--insert[data-v-5d1323ee] {\n    background: var(--select-option-hover-background-color);\n    color: var(--main-color);\n    border: 1px solid var(--main-border-color);\n}\n.magic-ai-btn--insert[data-v-5d1323ee]:hover,\n.magic-ai-btn--create[data-v-5d1323ee]:hover {\n    background: #5b7ee5;\n    color: #fff;\n    border-color: #5b7ee5;\n}\n.magic-ai-btn--create[data-v-5d1323ee],\n.magic-ai-btn--run[data-v-5d1323ee] {\n    background: var(--select-option-hover-background-color);\n    color: var(--main-color);\n    border: 1px solid var(--main-border-color);\n}\n.magic-ai-btn--run[data-v-5d1323ee]:disabled {\n    opacity: 0.5;\n    cursor: default;\n}\n.magic-ai-query-status[data-v-5d1323ee],\n.magic-ai-query-summary[data-v-5d1323ee] {\n    margin-top: 8px;\n    font-size: 12px;\n    color: var(--main-color);\n}\n.magic-ai-query-section + .magic-ai-query-section[data-v-5d1323ee] {\n    margin-top: 10px;\n}\n.magic-ai-query-result[data-v-5d1323ee] {\n    min-width: 0;\n    max-width: 100%;\n    word-break: normal;\n}\n.magic-ai-query-table-wrap[data-v-5d1323ee] {\n    margin-top: 6px;\n    width: 100%;\n    max-width: 100%;\n    max-height: 280px;\n    overflow: auto;\n    border: 1px solid var(--main-border-color);\n    border-radius: 4px;\n}\n.magic-ai-query-table-wrap[data-v-5d1323ee]::-webkit-scrollbar {\n    width: 8px;\n    height: 8px;\n}\n.magic-ai-query-table-wrap[data-v-5d1323ee]::-webkit-scrollbar-thumb {\n    background: var(--main-border-color);\n    border-radius: 4px;\n}\n.magic-ai-query-table-wrap table[data-v-5d1323ee] {\n    width: max-content;\n    min-width: 100%;\n    border-collapse: separate;\n    border-spacing: 0;\n    font-size: 12px;\n}\n.magic-ai-query-table-wrap th[data-v-5d1323ee],\n.magic-ai-query-table-wrap td[data-v-5d1323ee] {\n    padding: 4px 8px;\n    border-bottom: 1px solid var(--main-border-color);\n    text-align: left;\n    white-space: nowrap;\n    word-break: normal;\n}\n.magic-ai-query-table-wrap th[data-v-5d1323ee] {\n    position: sticky;\n    top: 0;\n    z-index: 1;\n    background: var(--main-background-color);\n}\n.magic-ai-query-table-wrap th[data-v-5d1323ee]:first-child,\n.magic-ai-query-table-wrap td[data-v-5d1323ee]:first-child {\n    position: sticky;\n    left: 0;\n    z-index: 1;\n    background: var(--main-background-color);\n}\n.magic-ai-query-table-wrap th[data-v-5d1323ee]:first-child {\n    z-index: 2;\n}\n.magic-ai-btn--replace[data-v-5d1323ee] {\n    background: var(--select-option-hover-background-color);\n    color: var(--main-color);\n    border: 1px solid var(--main-border-color);\n}\n.magic-ai-btn--replace[data-v-5d1323ee]:hover {\n    background: #5b7ee5;\n    color: #fff;\n    border-color: #5b7ee5;\n}\n.magic-ai-btn--copy[data-v-5d1323ee] {\n    background: transparent;\n    color: var(--main-color);\n    border: 1px solid var(--main-border-color);\n}\n.magic-ai-btn--copy[data-v-5d1323ee]:hover {\n    background: var(--select-option-hover-background-color);\n}\n\n/* Loading dots */\n.magic-ai-loading[data-v-5d1323ee] {\n    display: flex;\n    gap: 5px;\n    align-items: center;\n    padding: 4px 0;\n}\n.magic-ai-loading span[data-v-5d1323ee] {\n    width: 6px;\n    height: 6px;\n    border-radius: 50%;\n    background: var(--main-icon-color, #999);\n    animation: aiDot-5d1323ee 1.4s infinite ease-in-out;\n}\n.magic-ai-loading span[data-v-5d1323ee]:nth-child(2) { animation-delay: 0.2s;\n}\n.magic-ai-loading span[data-v-5d1323ee]:nth-child(3) { animation-delay: 0.4s;\n}\n@keyframes aiDot-5d1323ee {\n0%, 80%, 100% { transform: scale(0.5); opacity: 0.3;\n}\n40% { transform: scale(1); opacity: 1;\n}\n}\n\n/* Input area */\n.magic-ai-run-error[data-v-5d1323ee] {\n    margin: 0 12px 8px;\n    padding: 8px 10px;\n    border: 1px solid #f0c36d;\n    background: #fff8e8;\n    color: #6b4e16;\n    border-radius: 6px;\n    font-size: 12px;\n    line-height: 1.5;\n}\n.magic-ai-run-error-text[data-v-5d1323ee] {\n    max-height: 72px;\n    overflow: auto;\n    word-break: break-all;\n}\n.magic-ai-run-error-actions[data-v-5d1323ee] {\n    display: flex;\n    gap: 8px;\n    margin-top: 6px;\n}\n.magic-ai-run-error-actions button[data-v-5d1323ee] {\n    border: 1px solid #d7b56a;\n    background: #fff;\n    color: #6b4e16;\n    border-radius: 4px;\n    padding: 2px 8px;\n    cursor: pointer;\n}\n.magic-ai-focus[data-v-5d1323ee] {\n    display: flex;\n    align-items: center;\n    justify-content: space-between;\n    margin: 0 0 8px;\n    padding: 4px 8px;\n    border-radius: 4px;\n    background: var(--main-hover-background-color, rgba(91, 126, 229, 0.12));\n    color: var(--main-color);\n    font-size: 12px;\n}\n.magic-ai-focus button[data-v-5d1323ee] {\n    border: none;\n    background: transparent;\n    color: inherit;\n    cursor: pointer;\n}\n.magic-ai-input-area[data-v-5d1323ee] {\n    border-top: 1px solid var(--main-border-color);\n    padding: 10px 14px 12px;\n    background: var(--main-background-color);\n    flex-shrink: 0;\n}\n\n/* Model selector */\n.magic-ai-model-selector[data-v-5d1323ee] {\n    display: flex;\n    gap: 6px;\n    margin-bottom: 8px;\n}\n.magic-ai-select-wrap[data-v-5d1323ee] {\n    flex: 1;\n    position: relative;\n    display: flex;\n    align-items: center;\n}\n.magic-ai-select-wrap--model[data-v-5d1323ee] {\n    flex: 1.5;\n}\n.magic-ai-select[data-v-5d1323ee] {\n    width: 100%;\n    height: 30px;\n    padding: 0 22px 0 8px;\n    border: 1px solid var(--main-border-color);\n    border-radius: 6px;\n    background: var(--main-background-color);\n    color: var(--main-color);\n    font-size: 12px;\n    outline: none;\n    cursor: pointer;\n    appearance: none;\n    -webkit-appearance: none;\n    transition: border-color 0.15s;\n}\n.magic-ai-select[data-v-5d1323ee]:focus {\n    border-color: #5b7ee5;\n}\n.magic-ai-select-arrow[data-v-5d1323ee] {\n    position: absolute;\n    right: 8px;\n    pointer-events: none;\n    opacity: 0.5;\n    color: var(--main-color);\n}\n\n/* Toolbar */\n.magic-ai-input-toolbar[data-v-5d1323ee] {\n    display: flex;\n    align-items: center;\n    justify-content: space-between;\n    margin-bottom: 8px;\n}\n.magic-ai-context-toggle[data-v-5d1323ee] {\n    display: flex;\n    align-items: center;\n    gap: 5px;\n    cursor: pointer;\n    user-select: none;\n}\n.magic-ai-context-toggle input[data-v-5d1323ee] {\n    cursor: pointer;\n    accent-color: #5b7ee5;\n    width: 14px;\n    height: 14px;\n}\n.magic-ai-toggle-text[data-v-5d1323ee] {\n    font-size: 11px;\n    color: var(--empty-color);\n}\n.magic-ai-clear-btn[data-v-5d1323ee] {\n    padding: 3px 8px;\n    background: transparent;\n    border: 1px solid var(--main-border-color);\n    border-radius: 5px;\n    font-size: 11px;\n    cursor: pointer;\n    color: var(--empty-color);\n    display: flex;\n    align-items: center;\n    gap: 3px;\n    transition: all 0.15s;\n    font-family: inherit;\n}\n.magic-ai-clear-btn[data-v-5d1323ee]:hover:not(:disabled) {\n    background: var(--select-option-hover-background-color);\n    color: var(--main-color);\n    border-color: var(--main-color);\n}\n.magic-ai-clear-btn[data-v-5d1323ee]:disabled { opacity: 0.3; cursor: default;\n}\n\n/* Input wrapper */\n.magic-ai-input-wrapper[data-v-5d1323ee] {\n    display: flex;\n    gap: 8px;\n    align-items: flex-end;\n}\n.magic-ai-textarea[data-v-5d1323ee] {\n    flex: 1;\n    min-height: 56px;\n    max-height: 120px;\n    padding: 8px 12px;\n    border: 1px solid var(--main-border-color);\n    border-radius: 10px;\n    resize: none;\n    font-size: 13px;\n    background: var(--main-background-color);\n    color: var(--main-color);\n    font-family: inherit;\n    line-height: 1.5;\n    outline: none;\n    transition: border-color 0.2s, box-shadow 0.2s;\n}\n.magic-ai-textarea[data-v-5d1323ee]:focus {\n    border-color: #5b7ee5;\n    box-shadow: 0 0 0 2px rgba(91, 126, 229, 0.12);\n}\n.magic-ai-textarea[data-v-5d1323ee]:disabled { opacity: 0.5; cursor: not-allowed;\n}\n.magic-ai-textarea[data-v-5d1323ee]::placeholder { color: var(--empty-color); font-size: 12px;\n}\n\n/* Send button */\n.magic-ai-send-btn[data-v-5d1323ee] {\n    width: 36px;\n    height: 36px;\n    border-radius: 10px;\n    background: linear-gradient(135deg, #5b7ee5 0%, #4da6e8 100%);\n    border: none;\n    cursor: pointer;\n    display: flex;\n    align-items: center;\n    justify-content: center;\n    flex-shrink: 0;\n    transition: all 0.2s;\n    color: #fff;\n}\n.magic-ai-send-btn[data-v-5d1323ee]:hover:not(:disabled) {\n    transform: translateY(-1px);\n    box-shadow: 0 3px 10px rgba(91, 126, 229, 0.3);\n}\n.magic-ai-send-btn[data-v-5d1323ee]:active:not(:disabled) {\n    transform: translateY(0);\n}\n.magic-ai-send-btn[data-v-5d1323ee]:disabled {\n    background: var(--main-border-color);\n    cursor: not-allowed;\n    opacity: 0.5;\n}\n\n/* Streaming cursor */\n.magic-ai-cursor[data-v-5d1323ee] {\n    display: inline;\n    animation: blink-5d1323ee 1s step-end infinite;\n    color: var(--main-color);\n    font-weight: bold;\n}\n@keyframes blink-5d1323ee {\n0%, 50% { opacity: 1;\n}\n51%, 100% { opacity: 0;\n}\n}\n\n/* Code block global styles */\n.magic-ai-message-content .magic-ai-code-block {\n    background: #1a1b26;\n    border-radius: 8px;\n    margin: 8px 0;\n    overflow: hidden;\n    border: 1px solid rgba(255, 255, 255, 0.06);\n}\n.magic-ai-message-content .magic-ai-code-block pre {\n    margin: 0;\n    padding: 14px 16px;\n    overflow-x: auto;\n}\n.magic-ai-message-content .magic-ai-code-block pre::-webkit-scrollbar {\n    height: 4px;\n}\n.magic-ai-message-content .magic-ai-code-block pre::-webkit-scrollbar-thumb {\n    background: rgba(255, 255, 255, 0.15);\n    border-radius: 2px;\n}\n.magic-ai-message-content .magic-ai-code-block code {\n    color: #c0caf5;\n    font-family: 'JetBrainsMono', 'Fira Code', Consolas, 'Courier New', monospace;\n    font-size: 12px;\n    line-height: 1.6;\n    white-space: pre;\n}\n.magic-ai-message-content .magic-ai-inline-code {\n    background: var(--select-option-hover-background-color);\n    padding: 1px 6px;\n    border-radius: 4px;\n    font-family: 'JetBrainsMono', Consolas, monospace;\n    font-size: 12px;\n    color: var(--main-color);\n}\n.magic-ai-message-content h2,\n.magic-ai-message-content h3,\n.magic-ai-message-content h4 {\n    margin: 10px 0 4px;\n    font-weight: 600;\n    line-height: 1.4;\n}\n.magic-ai-message-content h2 { font-size: 15px;\n}\n.magic-ai-message-content h3 { font-size: 14px;\n}\n.magic-ai-message-content h4 { font-size: 13px;\n}\n.magic-ai-message-content ul {\n    margin: 4px 0;\n    padding-left: 18px;\n}\n.magic-ai-message-content li {\n    margin: 3px 0;\n    line-height: 1.5;\n}\n.magic-ai-message-content strong {\n    font-weight: 600;\n}\n\n.magic-schema-anchor {\n    display: none;\n}\n.magic-data-resource > ul li .magic-schema-caret {\n    display: inline-block;\n    width: 12px;\n    color: var(--resource-span-color);\n}\n.magic-data-resource > ul li .magic-schema-inline {\n    display: block;\n    white-space: normal;\n    margin: 2px 0 6px 8px;\n    padding-left: 8px;\n    border-left: 1px solid var(--main-border-color);\n}\n.magic-data-resource > ul li .magic-schema-node,\n.magic-data-resource > ul li .magic-schema-col,\n.magic-data-resource > ul li .magic-schema-empty {\n    display: flex;\n    align-items: center;\n    gap: 6px;\n    line-height: 20px;\n    min-height: 20px;\n    padding: 0 4px;\n    white-space: nowrap;\n}\n.magic-data-resource > ul li .magic-schema-node {\n    cursor: pointer;\n}\n.magic-data-resource > ul li .magic-schema-node:hover {\n    background: var(--tree-hover-background-color, var(--main-hover-background-color));\n}\n.magic-data-resource > ul li .magic-schema-arrow {\n    width: 12px;\n    flex: none;\n    color: var(--resource-span-color);\n}\n.magic-data-resource > ul li .magic-schema-cols {\n    margin-left: 14px;\n}\n.magic-data-resource > ul li .magic-schema-col {\n    justify-content: space-between;\n    color: var(--resource-span-color);\n}\n.magic-data-resource > ul li .magic-schema-col em,\n.magic-data-resource > ul li .magic-schema-empty {\n    font-style: normal;\n    opacity: 0.75;\n}\n";
document.head.appendChild(__vite_style__);
var MagicAI = function(vue) {
  "use strict";
  var localZhCN = {
    name: "\u7B80\u4F53\u4E2D\u6587",
    ai: {
      name: "AI Coding",
      title: "AI \u52A9\u624B",
      open: "\u6253\u5F00 AI \u5BF9\u8BDD",
      welcome: "AI Coding \u52A9\u624B",
      welcomeDesc: "\u6211\u53EF\u4EE5\u5E2E\u4F60\u6309\u7167 magic-api \u811A\u672C\u8BED\u6CD5\u751F\u6210\u4EE3\u7801\uFF0C\u8BF7\u63CF\u8FF0\u4F60\u7684\u9700\u6C42\u3002",
      placeholder: "\u63CF\u8FF0\u4F60\u9700\u8981\u5B9E\u73B0\u7684\u529F\u80FD\uFF0C\u6309 Enter \u53D1\u9001\uFF0CShift+Enter \u6362\u884C...",
      send: "\u53D1\u9001",
      clear: "\u6E05\u7A7A\u5BF9\u8BDD",
      useContext: "\u643A\u5E26\u5F53\u524D\u4EE3\u7801\u4F5C\u4E3A\u4E0A\u4E0B\u6587",
      insert: "\u63D2\u5165\u5230\u7F16\u8F91\u5668",
      replace: "\u66FF\u6362\u7F16\u8F91\u5668\u5185\u5BB9",
      copy: "\u590D\u5236\u4EE3\u7801",
      copySuccess: "\u4EE3\u7801\u5DF2\u590D\u5236\u5230\u526A\u8D34\u677F",
      user: "\u6211",
      assistant: "AI",
      provider: "\u63D0\u4F9B\u5546",
      model: "\u6A21\u578B",
      switchFailed: "\u5207\u6362\u6A21\u578B\u5931\u8D25\uFF0C\u8BF7\u68C0\u67E5\u914D\u7F6E",
      schema: "\u8868\u7ED3\u6784",
      schemaName: "\u6570\u636E\u6E90\u8868\u7ED3\u6784",
      createTitle: "\u65B0\u5EFA\u63A5\u53E3",
      createSaved: "\u63A5\u53E3\u5DF2\u4FDD\u5B58\uFF0C\u53EF\u5728\u4E0B\u65B9\u5728\u7EBF\u8BD5\u8C03\u6B63\u5F0F\u8DEF\u5F84",
      testTitle: "\u5728\u7EBF\u6D4B\u8BD5",
      testSend: "\u53D1\u9001\u8BF7\u6C42",
      testClose: "\u5173\u95ED",
      testMethod: "\u65B9\u6CD5",
      testPath: "\u8BF7\u6C42\u8DEF\u5F84",
      testParams: "\u53C2\u6570",
      testParamValue: "\u53C2\u6570\u503C",
      testRunning: "\u8BF7\u6C42\u4E2D\u2026",
      testEmptyParams: "\u6B64\u63A5\u53E3\u6CA1\u6709\u58F0\u660E\u53C2\u6570",
      testHint: "\u5BF9 magic-api.prefix + \u5206\u7EC4\u8DEF\u5F84\u53D1\u771F\u5B9E HTTP \u8BF7\u6C42\uFF08\u542B Magic-Request-* \u8C03\u8BD5\u5934\uFF09\u3002\u300C\u9501\u5B9A\u300D\u53EA\u662F\u8D44\u6E90\u4E0D\u53EF\u7F16\u8F91\uFF1B\u300C\u8FDC\u7A0B\u63A8\u9001\u300D\u624D\u662F\u628A\u63A5\u53E3\u540C\u6B65\u5230\u8FDC\u7AEF\u73AF\u5883\uFF08\u672C\u9762\u677F\u4E0D\u63D0\u4F9B\u63A8\u9001\uFF09\u3002",
      testSuccess: "\u8BF7\u6C42\u5B8C\u6210",
      testFailed: "\u8BF7\u6C42\u5931\u8D25"
    }
  };
  var localEn = {
    name: "English",
    ai: {
      name: "AI Coding",
      title: "AI Assistant",
      open: "Open AI Dialog",
      welcome: "AI Coding Assistant",
      welcomeDesc: "I can help you generate code according to magic-api script syntax. Please describe your requirements.",
      placeholder: "Describe the function you need to implement, press Enter to send, Shift+Enter to wrap...",
      send: "Send",
      clear: "Clear Chat",
      useContext: "Include current code as context",
      insert: "Insert to Editor",
      replace: "Replace Editor Content",
      copy: "Copy Code",
      copySuccess: "Code copied to clipboard",
      user: "Me",
      assistant: "AI",
      provider: "Provider",
      model: "Model",
      switchFailed: "Failed to switch model, please check configuration",
      schema: "Schema",
      schemaName: "Datasource Schema",
      createTitle: "Create API",
      createSaved: "Saved. You can online-test the real path below.",
      testTitle: "Online Test",
      testSend: "Send Request",
      testClose: "Close",
      testMethod: "Method",
      testPath: "Request Path",
      testParams: "Parameters",
      testParamValue: "Value",
      testRunning: "Sending\u2026",
      testEmptyParams: "This API has no declared parameters",
      testHint: "Sends a real HTTP request to magic-api.prefix + group path (with Magic-Request-* debug headers). Lock only makes a resource read-only; remote push syncs APIs to another environment (not available in this panel).",
      testSuccess: "Request finished",
      testFailed: "Request failed"
    }
  };
  let runtime = {
    constants: null,
    Message: null,
    bus: null,
    request: null
  };
  function setRuntime(partial) {
    runtime = { ...runtime, ...partial };
  }
  function getRuntime() {
    return runtime;
  }
  function joinRequestPath(groupPath, apiPath) {
    return ("/" + (groupPath || "") + "/" + (apiPath || "")).replace(/\/+/g, "/") || "/";
  }
  function runApiOnlineTest({ id, method, relativePath, params }) {
    const { request, constants, bus, Message } = getRuntime();
    if (!request || !constants) {
      return Promise.reject(new Error("\u5728\u7EBF\u6D4B\u8BD5\u672A\u5C31\u7EEA\uFF1A\u7F3A\u5C11 request/constants"));
    }
    const headers = {};
    headers[constants.HEADER_REQUEST_CLIENT_ID] = constants.CLIENT_ID;
    headers[constants.HEADER_REQUEST_SCRIPT_ID] = id;
    headers[constants.HEADER_MAGIC_TOKEN] = constants.HEADER_MAGIC_TOKEN_VALUE;
    headers[constants.HEADER_REQUEST_BREAKPOINTS] = "";
    const verb = (method || "GET").toUpperCase();
    const values = params || {};
    const config = {
      baseURL: constants.SERVER_URL,
      url: relativePath,
      method: verb,
      headers,
      withCredentials: true,
      responseType: "json",
      validateStatus: () => true
    };
    if (verb === "POST") {
      config.headers["Content-Type"] = "application/x-www-form-urlencoded";
      config.data = values;
    } else {
      config.params = values;
    }
    if (bus && Message && Message.SWITCH_TOOLBAR) {
      bus.$emit(Message.SWITCH_TOOLBAR, "log");
    }
    return request.execute(config);
  }
  function displayUrl(relativePath) {
    const { constants } = getRuntime();
    const base = constants && constants.SERVER_URL ? String(constants.SERVER_URL).replace(/\/+$/, "") : "";
    const path = relativePath || "";
    return base + (path.startsWith("/") ? path : "/" + path);
  }
  var magicAiDialog_vue_vue_type_style_index_0_scoped_true_lang = "";
  var magicAiDialog_vue_vue_type_style_index_1_lang = "";
  var _export_sfc = (sfc, props) => {
    const target = sfc.__vccOpts || sfc;
    for (const [key, val] of props) {
      target[key] = val;
    }
    return target;
  };
  const _hoisted_1$1 = { class: "magic-ai-panel-header" };
  const _hoisted_2 = { class: "magic-ai-header-actions" };
  const _hoisted_3 = {
    key: 1,
    class: "magic-ai-create-mask"
  };
  const _hoisted_4 = { class: "magic-ai-create" };
  const _hoisted_5 = { class: "magic-ai-create-actions" };
  const _hoisted_6 = ["disabled"];
  const _hoisted_7 = {
    key: 2,
    class: "magic-ai-create-mask"
  };
  const _hoisted_8 = { class: "magic-ai-create magic-ai-create--test" };
  const _hoisted_9 = ["value"];
  const _hoisted_10 = ["value"];
  const _hoisted_11 = {
    key: 0,
    class: "magic-ai-create-hint"
  };
  const _hoisted_12 = { class: "magic-ai-test-param-name" };
  const _hoisted_13 = ["onUpdate:modelValue", "placeholder"];
  const _hoisted_14 = { class: "magic-ai-create-actions" };
  const _hoisted_15 = ["disabled"];
  const _hoisted_16 = ["disabled"];
  const _hoisted_17 = {
    key: 2,
    class: "magic-ai-test-response"
  };
  const _hoisted_18 = {
    key: 0,
    class: "magic-ai-history-empty"
  };
  const _hoisted_19 = ["onContextmenu"];
  const _hoisted_20 = ["onKeydown", "onBlur"];
  const _hoisted_21 = ["onClick"];
  const _hoisted_22 = { class: "magic-ai-container" };
  const _hoisted_23 = {
    key: 0,
    class: "magic-ai-welcome"
  };
  const _hoisted_24 = { class: "magic-ai-suggestions" };
  const _hoisted_25 = ["onClick"];
  const _hoisted_26 = { class: "magic-ai-message-avatar" };
  const _hoisted_27 = { key: 0 };
  const _hoisted_28 = { key: 1 };
  const _hoisted_29 = { class: "magic-ai-message-content" };
  const _hoisted_30 = ["innerHTML"];
  const _hoisted_31 = { key: 1 };
  const _hoisted_32 = {
    key: 2,
    class: "magic-ai-cursor"
  };
  const _hoisted_33 = {
    key: 0,
    class: "magic-ai-code-actions"
  };
  const _hoisted_34 = ["onClick"];
  const _hoisted_35 = ["onClick"];
  const _hoisted_36 = ["onClick"];
  const _hoisted_37 = ["onClick"];
  const _hoisted_38 = ["onClick", "disabled"];
  const _hoisted_39 = ["onClick", "disabled"];
  const _hoisted_40 = ["onClick"];
  const _hoisted_41 = {
    key: 1,
    class: "magic-ai-query-status"
  };
  const _hoisted_42 = {
    key: 2,
    class: "magic-ai-query-status"
  };
  const _hoisted_43 = {
    key: 3,
    class: "magic-ai-query-status"
  };
  const _hoisted_44 = {
    key: 4,
    class: "magic-ai-query-status"
  };
  const _hoisted_45 = {
    key: 5,
    class: "magic-ai-query-result"
  };
  const _hoisted_46 = {
    key: 0,
    class: "magic-ai-query-summary"
  };
  const _hoisted_47 = {
    key: 1,
    class: "magic-ai-query-summary"
  };
  const _hoisted_48 = { class: "magic-ai-query-summary" };
  const _hoisted_49 = { key: 0 };
  const _hoisted_50 = { class: "magic-ai-query-table-wrap" };
  const _hoisted_51 = ["title"];
  const _hoisted_52 = {
    key: 0,
    class: "magic-ai-message magic-ai-message--assistant"
  };
  const _hoisted_53 = {
    key: 0,
    class: "magic-ai-run-error"
  };
  const _hoisted_54 = { class: "magic-ai-run-error-text" };
  const _hoisted_55 = { class: "magic-ai-run-error-actions" };
  const _hoisted_56 = { class: "magic-ai-input-area" };
  const _hoisted_57 = {
    key: 0,
    class: "magic-ai-model-selector"
  };
  const _hoisted_58 = { class: "magic-ai-select-wrap" };
  const _hoisted_59 = ["value"];
  const _hoisted_60 = ["value"];
  const _hoisted_61 = { class: "magic-ai-select-wrap magic-ai-select-wrap--model" };
  const _hoisted_62 = ["value"];
  const _hoisted_63 = ["value"];
  const _hoisted_64 = {
    key: 1,
    class: "magic-ai-focus"
  };
  const _hoisted_65 = { class: "magic-ai-input-toolbar" };
  const _hoisted_66 = { class: "magic-ai-context-toggle" };
  const _hoisted_67 = ["disabled"];
  const _hoisted_68 = { class: "magic-ai-input-wrapper" };
  const _hoisted_69 = ["disabled"];
  const _hoisted_70 = ["disabled"];
  const HISTORY_KEY = "magic-ai-sessions";
  const CURRENT_KEY = "magic-ai-current";
  const WIDTH_KEY = "magic-ai-panel-width";
  const STORAGE_KEY_PROVIDER = "magic-ai-provider";
  const STORAGE_KEY_MODEL = "magic-ai-model";
  const _sfc_main$1 = {
    __name: "magic-ai-dialog",
    props: {
      bus: Object,
      request: Object,
      modal: Object
    },
    setup(__props, { expose: __expose }) {
      const props = __props;
      const readJson = (key, fallback) => {
        try {
          const text = localStorage.getItem(key);
          return text ? JSON.parse(text) : fallback;
        } catch (e) {
          return fallback;
        }
      };
      const visible = vue.ref(false);
      const panelWidth = vue.ref(Number(localStorage.getItem(WIDTH_KEY)) || 420);
      const popupHost = vue.ref(null);
      let popupWindow = null;
      const lastError = vue.ref(null);
      const recentSql = vue.ref("");
      const focusTable = vue.ref("");
      const createForm = vue.ref(null);
      const testForm = vue.ref(null);
      const messages = vue.ref(readJson(CURRENT_KEY, []));
      const sessions = vue.ref(readJson(HISTORY_KEY, []));
      const showHistory = vue.ref(false);
      const editingId = vue.ref(null);
      const editingTitle = vue.ref("");
      const renameInput = vue.ref(null);
      const historyMenu = vue.ref(null);
      const inputText = vue.ref("");
      const loading = vue.ref(false);
      const streaming = vue.ref(false);
      const useCurrentCode = vue.ref(false);
      const messagesContainer = vue.ref(null);
      const inputRef = vue.ref(null);
      const activeProvider = vue.ref("");
      const activeModel = vue.ref("");
      const configuredProviders = vue.ref([]);
      const configLoaded = vue.ref(false);
      const loadLocalSelection = () => {
        try {
          const p = localStorage.getItem(STORAGE_KEY_PROVIDER);
          const m = localStorage.getItem(STORAGE_KEY_MODEL);
          if (p)
            activeProvider.value = p;
          if (m)
            activeModel.value = m;
        } catch (e) {
        }
      };
      const saveLocalSelection = () => {
        try {
          localStorage.setItem(STORAGE_KEY_PROVIDER, activeProvider.value);
          localStorage.setItem(STORAGE_KEY_MODEL, activeModel.value);
        } catch (e) {
        }
      };
      const selectableProviders = vue.computed(() => {
        return configuredProviders.value.map((p) => ({ key: p.key, label: p.label || p.key }));
      });
      const availableModels = vue.computed(() => {
        const provider = activeProvider.value;
        const found = configuredProviders.value.find((p) => p.key === provider);
        return found && found.models ? found.models : [];
      });
      const loadAiConfig = () => {
        props.request.sendJson("/ai/config/get", {}).success((data) => {
          if (Array.isArray(data)) {
            configuredProviders.value = data;
          }
          loadLocalSelection();
          const providerKeys = configuredProviders.value.map((p) => p.key);
          if (!activeProvider.value || !providerKeys.includes(activeProvider.value)) {
            if (configuredProviders.value.length > 0) {
              activeProvider.value = configuredProviders.value[0].key;
              const models = configuredProviders.value[0].models || [];
              activeModel.value = models[0] || "";
              saveLocalSelection();
            }
          } else {
            const found = configuredProviders.value.find((p) => p.key === activeProvider.value);
            const models = found && found.models ? found.models : [];
            if (activeModel.value && !models.includes(activeModel.value)) {
              activeModel.value = models[0] || "";
              saveLocalSelection();
            }
          }
          configLoaded.value = true;
        }).error(() => {
          configLoaded.value = true;
        });
      };
      const onProviderChange = (e) => {
        const newProvider = e.target.value;
        activeProvider.value = newProvider;
        const found = configuredProviders.value.find((p) => p.key === newProvider);
        const models = found && found.models ? found.models : [];
        activeModel.value = models[0] || "";
        saveLocalSelection();
      };
      const onModelChange = (e) => {
        activeModel.value = e.target.value;
        saveLocalSelection();
      };
      const suggestions = [
        "\u6309 dnum \u67E5\u8BE2 ClickHouse operate \u6700\u8FD1 100 \u6761\uFF0C\u5E76\u65B0\u5EFA\u63A5\u53E3",
        "\u6309 dnum \u67E5\u8BE2 ClickHouse response\uFF0C\u518D\u5173\u8054 MySQL \u8BBE\u5907\u4FE1\u606F",
        "\u7528 redis.scan \u548C redis.get \u67E5\u8BE2\u4E00\u4E2A key\uFF0C\u53EA\u8BFB",
        "\u5199\u4E00\u4E2A GET \u63A5\u53E3\uFF0C\u8FD4\u56DE\u56FA\u5B9A JSON"
      ];
      vue.watch(messages, (value) => {
        try {
          localStorage.setItem(CURRENT_KEY, JSON.stringify(value));
        } catch (e) {
        }
      }, { deep: true });
      const persistSessions = () => {
        try {
          localStorage.setItem(HISTORY_KEY, JSON.stringify(sessions.value.slice(0, 30)));
        } catch (e) {
        }
      };
      const archiveCurrent = () => {
        const list = messages.value.filter((item) => item && item.content);
        if (!list.length)
          return;
        const firstUser = list.find((item) => item.role === "user");
        const title = (firstUser && firstUser.content || list[0].content).slice(0, 28);
        sessions.value.unshift({
          id: Date.now(),
          title,
          messages: list.map((item) => ({ role: item.role, content: item.content }))
        });
        sessions.value = sessions.value.slice(0, 30);
        persistSessions();
      };
      const newChat = () => {
        archiveCurrent();
        messages.value = [];
        showHistory.value = false;
        historyMenu.value = null;
      };
      const openSession = (session) => {
        archiveCurrent();
        messages.value = (session.messages || []).map((item) => ({ role: item.role, content: item.content }));
        showHistory.value = false;
        scrollToBottom();
      };
      const openHistoryMenu = (event, session) => {
        historyMenu.value = { session, x: event.clientX, y: event.clientY };
      };
      const closeHistoryMenu = () => {
        historyMenu.value = null;
      };
      vue.onMounted(() => document.addEventListener("click", closeHistoryMenu));
      vue.onBeforeUnmount(() => {
        document.removeEventListener("click", closeHistoryMenu);
        closePopup();
      });
      const renameFromMenu = () => {
        const session = historyMenu.value && historyMenu.value.session;
        historyMenu.value = null;
        if (session) {
          startRename(session);
        }
      };
      const deleteFromMenu = () => {
        const session = historyMenu.value && historyMenu.value.session;
        historyMenu.value = null;
        if (!session) {
          return;
        }
        props.modal.confirm("\u5220\u9664\u4F1A\u8BDD", "\u5220\u9664\u300C" + (session.title || "\u672A\u547D\u540D") + "\u300D\uFF1F", () => {
          sessions.value = sessions.value.filter((item) => item.id !== session.id);
          if (editingId.value === session.id) {
            editingId.value = null;
          }
          persistSessions();
        });
      };
      const startRename = (session) => {
        editingId.value = session.id;
        editingTitle.value = session.title || "";
        vue.nextTick(() => {
          const input = Array.isArray(renameInput.value) ? renameInput.value[0] : renameInput.value;
          if (input && input.focus) {
            input.focus();
            input.select();
          }
        });
      };
      const saveTitle = (session) => {
        if (editingId.value !== session.id) {
          return;
        }
        const title = editingTitle.value.trim().slice(0, 40);
        editingId.value = null;
        if (!title || title === session.title) {
          return;
        }
        session.title = title;
        persistSessions();
      };
      const compactLog = (text) => {
        const lines = String(text || "").split(/\r?\n/);
        const kept = [];
        let frames = 0;
        for (let i = 0; i < lines.length; i++) {
          const line = lines[i];
          if (/^\s+at /.test(line)) {
            frames++;
            if (frames > 3) {
              continue;
            }
          }
          kept.push(line);
          if (kept.length >= 24) {
            break;
          }
        }
        return kept.join("\n").trim();
      };
      const showRunNotice = () => {
        visible.value = true;
        if (!configLoaded.value) {
          loadAiConfig();
        }
      };
      const rememberRunLog = (lines) => {
        const list = Array.isArray(lines) ? lines : [];
        for (let i = 0; i < list.length; i++) {
          const text = String(list[i] || "");
          if (/执行SQL|Execute SQL/.test(text)) {
            recentSql.value = compactLog(text);
          }
          if (!/\sERROR\s/.test(text)) {
            continue;
          }
          const message = compactLog(text);
          if (!message) {
            continue;
          }
          const sql = recentSql.value ? "\u6267\u884C\u7684 SQL\uFF1A\n" + recentSql.value + "\n\n" : "";
          lastError.value = { title: "\u8FD0\u884C\u65E5\u5FD7\u6709\u9519\u8BEF", message: sql + message };
          showRunNotice();
        }
      };
      const diagnoseError = () => {
        if (!lastError.value || !lastError.value.message) {
          props.modal.alert("\u5148\u5728\u63A7\u5236\u53F0\u8FD0\u884C\u4E00\u6B21\uFF0C\u7B49\u8FD0\u884C\u65E5\u5FD7\u91CC\u51FA\u73B0 ERROR \u540E\u518D\u8BCA\u65AD", "\u8BCA\u65AD");
          return;
        }
        visible.value = true;
        if (!configLoaded.value) {
          loadAiConfig();
        }
        useCurrentCode.value = true;
        inputText.value = "\u8BF7\u6839\u636E\u4E0B\u9762\u7684\u8FD0\u884C\u60C5\u51B5\u8BCA\u65AD\u3002\u63A5\u53E3\u8FD4\u56DE\u7ED9\u8C03\u7528\u65B9\u7684\u5931\u8D25\u4FE1\u606F\u4ECD\u7136\u662F\u300C\u7CFB\u7EDF\u5185\u90E8\u51FA\u73B0\u9519\u8BEF\u300D\u3002\u8BF4\u660E\u539F\u56E0\uFF0C\u5E76\u7ED9\u51FA\u4E00\u4EFD\u53EF\u76F4\u63A5\u66FF\u6362\u7684\u5B8C\u6574\u811A\u672C\u3002\u5148\u4E0D\u8981\u8BF4\u5DF2\u7ECF\u6539\u597D\uFF0C\u6211\u786E\u8BA4\u540E\u518D\u70B9\u300C\u66FF\u6362\u4EE3\u7801\u300D\u3002\n\n" + lastError.value.message;
        sendMessage();
      };
      if (props.bus && props.bus.$event) {
        props.bus.$event("log", ([lines]) => rememberRunLog(lines));
        props.bus.$event("logs", ([lines]) => rememberRunLog(lines));
      }
      props.bus.$on("ai-focus-table", (table) => {
        const name = table && table.name ? String(table.name) : "";
        if (!name) {
          return;
        }
        focusTable.value = name;
        notify("\u4E0B\u4E00\u53E5\u4F1A\u5E26\u4E0A\u8868 " + name);
      });
      props.bus.$on("ai-run-result", (body) => {
        const text = typeof body === "string" ? body : "";
        let parsed = null;
        try {
          parsed = JSON.parse(text);
        } catch (e) {
          return;
        }
        if (!parsed || parsed.code !== 1 || !Array.isArray(parsed.data) || parsed.data.length > 0) {
          return;
        }
        const sql = recentSql.value ? "\n\u6267\u884C\u7684 SQL\uFF1A\n" + recentSql.value : "";
        lastError.value = {
          title: "\u8FD0\u884C\u7ED3\u679C\u662F\u7A7A\u5217\u8868",
          message: "\u63A5\u53E3\u8FD4\u56DE\u6210\u529F\uFF0Cdata \u662F\u7A7A\u5217\u8868\u3002\u8BF7\u5224\u65AD\u662F\u67E5\u8BE2\u6761\u4EF6\u6CA1\u6709\u547D\u4E2D\u6570\u636E\uFF0C\u8FD8\u662F SQL \u5199\u9519\u4E86\u3002" + sql
        };
        showRunNotice();
      });
      props.bus.$on("ai-dialog-open", () => {
        visible.value = true;
        if (!configLoaded.value) {
          loadAiConfig();
        }
        vue.nextTick(() => inputRef.value && inputRef.value.focus());
      });
      const panelStyle = vue.computed(() => popupHost.value ? null : { width: clampWidth(panelWidth.value) + "px" });
      const clampWidth = (width) => Math.min(Math.max(width || 420, 360), Math.max(360, window.innerWidth - 80));
      const startResize = (event) => {
        const startX = event.clientX;
        const startWidth = clampWidth(panelWidth.value);
        const move = (e) => {
          panelWidth.value = clampWidth(startWidth + startX - e.clientX);
        };
        const up = () => {
          document.removeEventListener("mousemove", move);
          document.removeEventListener("mouseup", up);
          localStorage.setItem(WIDTH_KEY, String(panelWidth.value));
        };
        document.addEventListener("mousemove", move);
        document.addEventListener("mouseup", up);
      };
      const closePopup = () => {
        popupHost.value = null;
        if (popupWindow && !popupWindow.closed) {
          const win = popupWindow;
          popupWindow = null;
          win.close();
        }
        popupWindow = null;
      };
      const toggleWindow = () => {
        if (popupHost.value) {
          closePopup();
          return;
        }
        const win = window.open("", "magic-ai-window", "width=1040,height=760,resizable=yes");
        if (!win) {
          notify("\u6D4F\u89C8\u5668\u62E6\u622A\u4E86\u72EC\u7ACB\u7A97\u53E3\uFF0C\u8BF7\u5141\u8BB8\u5F39\u51FA\u7A97\u53E3");
          return;
        }
        win.document.open();
        win.document.write('<!DOCTYPE html><html><head><meta charset="utf-8"><title>AI Coding \u52A9\u624B</title></head><body class="magic-editor"><div id="magic-ai-host"></div></body></html>');
        win.document.close();
        document.querySelectorAll('link[rel="stylesheet"]').forEach((node) => {
          const link = win.document.createElement("link");
          link.rel = "stylesheet";
          link.href = node.href;
          win.document.head.appendChild(link);
        });
        document.querySelectorAll("style").forEach((node) => {
          win.document.head.appendChild(node.cloneNode(true));
        });
        const style = win.document.createElement("style");
        style.textContent = "html,body{margin:0;height:100%;overflow:hidden;background:var(--main-background-color,#fff)}body{position:relative}";
        win.document.head.appendChild(style);
        popupWindow = win;
        popupHost.value = win.document.getElementById("magic-ai-host");
        win.addEventListener("pagehide", () => {
          popupHost.value = null;
          popupWindow = null;
        });
      };
      const onClose = () => {
        visible.value = false;
        closePopup();
      };
      const sendSuggestion = (text) => {
        inputText.value = text;
        sendMessage();
      };
      const getBaseURL = () => {
        const path = window.location.pathname;
        const dir = path.endsWith("/") ? path.slice(0, -1) : path.substring(0, path.lastIndexOf("/"));
        return window.location.origin + dir;
      };
      const scriptIssues = (code) => {
        const issues = [];
        if (code.indexOf('"""') >= 0) {
          issues.push("\u4E0D\u8981\u4F7F\u7528\u4E09\u5F15\u53F7\uFF0CSQL \u7528\u666E\u901A\u5F15\u53F7\u5B57\u7B26\u4E32");
        }
        if (/&gt;|&lt;|&amp;gt;|&amp;lt;/.test(code)) {
          issues.push("\u6BD4\u8F83\u7B26\u76F4\u63A5\u5199 >=\u3001<=\u3001>\u3001<");
        }
        if (/\b(let|const)\b/.test(code)) {
          issues.push("\u4E0D\u8981\u4F7F\u7528 let \u6216 const\uFF0C\u6539\u6210 var");
        }
        if (/===|!==/.test(code)) {
          issues.push("\u4E0D\u8981\u4F7F\u7528 === \u6216 !==");
        }
        if (/=>/.test(code)) {
          issues.push("\u4E0D\u8981\u4F7F\u7528\u7BAD\u5934\u51FD\u6570");
        }
        if (/for\s*\(\s*var\s+\w+\s*=/.test(code)) {
          issues.push("\u4E0D\u8981\u5199 for (var i = 0; ...)\uFF0C\u6539\u6210 for (item in list)");
        }
        if (/\.map\s*\(/.test(code) || /\.length\b/.test(code)) {
          issues.push("\u4E0D\u8981\u4F7F\u7528 .map() \u6216 .length");
        }
        return issues;
      };
      const sendMessage = async (options) => {
        const rewriting = !!(options && options.rewrite);
        const text = inputText.value.trim();
        if (!text || loading.value)
          return;
        let currentCode = "";
        if (useCurrentCode.value) {
          props.bus.$emit("ai-get-current-code", (code) => {
            currentCode = code || "";
          });
          await vue.nextTick();
        }
        messages.value.push({ role: "user", content: text });
        inputText.value = "";
        loading.value = true;
        streaming.value = false;
        scrollToBottom();
        const history = messages.value.slice(0, -1).slice(-10).map((m) => ({
          role: m.role,
          content: m.content
        }));
        messages.value.push({ role: "assistant", content: "" });
        const msgIndex = messages.value.length - 1;
        scrollToBottom();
        const token = localStorage.getItem("magic-token") || "unauthorization";
        const baseURL = getBaseURL();
        try {
          const resp = await fetch(baseURL + "/ai/chat/stream", {
            method: "POST",
            headers: {
              "Content-Type": "application/json",
              "magic-token": token
            },
            body: JSON.stringify({
              message: text,
              history,
              currentCode: useCurrentCode.value ? currentCode : "",
              provider: activeProvider.value,
              model: activeModel.value,
              focusTable: focusTable.value || ""
            })
          });
          if (!resp.ok) {
            messages.value[msgIndex].content = "\u8BF7\u6C42\u5931\u8D25\uFF0C\u72B6\u6001\u7801: " + resp.status;
            scrollToBottom();
            return;
          }
          streaming.value = true;
          const reader = resp.body.getReader();
          const decoder = new TextDecoder();
          let buffer = "";
          while (true) {
            const { done, value } = await reader.read();
            if (done)
              break;
            buffer += decoder.decode(value, { stream: true });
            const lines = buffer.split("\n");
            buffer = lines.pop();
            for (const line of lines) {
              const trimmed = line.trim();
              if (!trimmed || trimmed.startsWith(":"))
                continue;
              if (trimmed.startsWith("event:done") || trimmed.startsWith("event: done")) {
                continue;
              }
              if (trimmed.startsWith("data:")) {
                const data = trimmed.substring(5);
                if (data.trim() === "[DONE]")
                  continue;
                try {
                  const text2 = JSON.parse(data);
                  messages.value[msgIndex].content += text2;
                } catch (e) {
                  messages.value[msgIndex].content += data;
                }
                scrollToBottom();
              }
            }
          }
          if (!messages.value[msgIndex].content.trim()) {
            messages.value[msgIndex].content = "AI\u8FD4\u56DE\u4E86\u7A7A\u5185\u5BB9\uFF0C\u8BF7\u68C0\u67E5\u914D\u7F6E\u3002";
          }
        } catch (e) {
          if (!messages.value[msgIndex].content) {
            messages.value[msgIndex].content = "\u8BF7\u6C42\u5931\u8D25\uFF0C\u8BF7\u68C0\u67E5AI\u914D\u7F6E\u662F\u5426\u6B63\u786E\u3002";
          } else {
            messages.value[msgIndex].content += "\n\n\u8FDE\u63A5\u4E2D\u65AD";
          }
          scrollToBottom();
        } finally {
          loading.value = false;
          streaming.value = false;
          const content = messages.value[msgIndex] && messages.value[msgIndex].content;
          const code = extractCode(content);
          const issues = code ? scriptIssues(code) : [];
          if (rewriting && issues.length) {
            messages.value[msgIndex].content += "\n\n\u4ECD\u9700\u624B\u6539\uFF1A\n- " + issues.join("\n- ");
          } else if (!rewriting && issues.length) {
            inputText.value = "\u521A\u624D\u7684\u811A\u672C\u4E0D\u80FD\u76F4\u63A5\u5728 magic-script \u91CC\u8FD0\u884C\uFF0C\u8BF7\u6309\u8FD9\u4E9B\u95EE\u9898\u91CD\u5199\u4E00\u4EFD\u5B8C\u6574\u811A\u672C\uFF0C\u53EA\u4FDD\u7559\u4E00\u4EFD\u4EE3\u7801\uFF1A\n- " + issues.join("\n- ");
            await sendMessage({ rewrite: true });
          } else if (code) {
            await runQuery(messages.value[msgIndex], code);
          }
        }
      };
      const onKeydown = (e) => {
        if (e.key === "Enter" && !e.shiftKey) {
          e.preventDefault();
          sendMessage();
        }
      };
      const clearMessages = () => {
        messages.value = [];
        showHistory.value = false;
      };
      const scrollToBottom = () => {
        vue.nextTick(() => {
          if (messagesContainer.value) {
            messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight;
          }
        });
      };
      const querySections = (result) => {
        if (result && Array.isArray(result.sections) && result.sections.length) {
          return result.sections;
        }
        return [result];
      };
      const sectionKind = (section) => {
        const rows = section && Array.isArray(section.rows) ? section.rows : [];
        if (!rows.length || Number(section.total) === 0) {
          return "empty";
        }
        const columns = section && Array.isArray(section.columns) ? section.columns : [];
        if (columns.length === 1 && columns[0] === "value" && rows.length === 1) {
          return "scalar";
        }
        return "table";
      };
      const isReadQuery = (code) => {
        return /\b(select|selectOne|selectValue|selectInt|page|count)\s*\(/i.test(code || "") || /\bredis\s*\.\s*(get|hget|hgetall|hkeys|lrange|llen|smembers|scard|zrange|type|ttl|exists|scan|keys)\s*\(/i.test(code || "");
      };
      const isApiDoc = (content) => {
        return /接口说明|请求路径|返回参数|返回示例/.test(content || "");
      };
      const downloadBlob = (blob, filename) => {
        const link = document.createElement("a");
        link.href = URL.createObjectURL(blob);
        link.download = filename;
        link.click();
        URL.revokeObjectURL(link.href);
      };
      const exportDoc = (content) => {
        const title = (String(content || "").match(/^#\s+(.+)$/m) || [, "\u63A5\u53E3\u6587\u6863"])[1].replace(/[\\/:*?"<>|]/g, "").trim().slice(0, 40) || "\u63A5\u53E3\u6587\u6863";
        downloadBlob(new Blob([content || ""], { type: "text/markdown;charset=utf-8" }), title + ".md");
      };
      const exportQuery = async (message, code) => {
        if (!message || !code || message.exporting || !isReadQuery(code)) {
          return;
        }
        message.exporting = true;
        message.exportError = "";
        const token = localStorage.getItem("magic-token") || "unauthorization";
        try {
          const resp = await fetch(getBaseURL() + "/ai/export", {
            method: "POST",
            headers: {
              "Content-Type": "application/json",
              "magic-token": token
            },
            body: JSON.stringify({ script: code })
          });
          if (!resp.ok) {
            message.exportError = await resp.text() || "\u5BFC\u51FA\u5931\u8D25";
            return;
          }
          downloadBlob(await resp.blob(), "query.csv");
        } catch (e) {
          message.exportError = "\u5BFC\u51FA\u5931\u8D25";
        } finally {
          message.exporting = false;
        }
      };
      const runQuery = async (message, code) => {
        if (!message || !code || message.querying || !isReadQuery(code)) {
          return;
        }
        message.querying = true;
        message.queryError = "";
        message.queryResult = null;
        const token = localStorage.getItem("magic-token") || "unauthorization";
        try {
          const resp = await fetch(getBaseURL() + "/ai/query", {
            method: "POST",
            headers: {
              "Content-Type": "application/json",
              "magic-token": token
            },
            body: JSON.stringify({ script: code })
          });
          const body = await resp.json();
          if (!body || body.code !== 1) {
            message.queryError = body && body.message || "\u67E5\u8BE2\u5931\u8D25";
          } else {
            message.queryResult = body.data;
          }
        } catch (e) {
          message.queryError = "\u67E5\u8BE2\u5931\u8D25";
        } finally {
          message.querying = false;
          scrollToBottom();
        }
      };
      const extractCode = (content) => {
        if (!content)
          return null;
        const match = content.match(/```[a-zA-Z0-9_-]*\s*\n?([\s\S]*?)```/);
        return match ? match[1].trim() : null;
      };
      const insertCode = (code) => {
        props.bus.$emit("ai-insert-code", code);
        notify("\u4EE3\u7801\u5DF2\u63D2\u5165\u5230\u7F16\u8F91\u5668");
      };
      const replaceCode = (code) => {
        props.modal.confirm("\u63D0\u793A", "\u786E\u5B9A\u8981\u66FF\u6362\u5F53\u524D\u7F16\u8F91\u5668\u4E2D\u7684\u5168\u90E8\u5185\u5BB9\u5417\uFF1F", () => {
          props.bus.$emit("ai-replace-code", code);
          notify("\u4EE3\u7801\u5DF2\u66FF\u6362");
        });
      };
      const copyWithTextarea = (code) => {
        const area = document.createElement("textarea");
        area.value = code;
        area.setAttribute("readonly", "readonly");
        area.style.position = "fixed";
        area.style.top = "0";
        area.style.left = "-9999px";
        document.body.appendChild(area);
        area.focus();
        area.select();
        area.setSelectionRange(0, area.value.length);
        let copied = false;
        try {
          copied = document.execCommand("copy");
        } catch (e) {
          copied = false;
        }
        document.body.removeChild(area);
        return copied;
      };
      const copyCode = (code) => {
        const done = () => notify("\u4EE3\u7801\u5DF2\u590D\u5236\u5230\u526A\u8D34\u677F");
        const fail = () => props.modal.alert("\u590D\u5236\u5931\u8D25\uFF0C\u8BF7\u624B\u52A8\u590D\u5236");
        if (navigator.clipboard && window.isSecureContext) {
          navigator.clipboard.writeText(code).then(done).catch(() => copyWithTextarea(code) ? done() : fail());
          return;
        }
        copyWithTextarea(code) ? done() : fail();
      };
      const notify = (text, ok = true) => {
        try {
          if (props.bus && typeof props.bus.status === "function") {
            props.bus.status(text, ok !== false);
            return;
          }
        } catch (e) {
        }
        props.modal.alert(text, "\u63D0\u793A");
      };
      const suggestParams = (code) => {
        const names = [];
        const pattern = /#\{([A-Za-z_][\w]*)\}/g;
        let found = pattern.exec(code || "");
        while (found) {
          if (names.indexOf(found[1]) < 0) {
            names.push(found[1]);
          }
          found = pattern.exec(code || "");
        }
        return names;
      };
      const suggestName = (code) => {
        const table = (code || "").match(/\bfrom\s+([A-Za-z_][\w]*)/i);
        if (table) {
          const raw = table[1];
          return "query" + raw.charAt(0).toUpperCase() + raw.slice(1);
        }
        return "newApi";
      };
      const createApi = (code) => {
        const name = suggestName(code);
        createForm.value = { name, path: "/" + name, method: "GET", parameters: suggestParams(code).join(","), script: code, saving: false };
      };
      const parseParamNames = (raw) => {
        if (!raw)
          return [];
        return String(raw).split(/[,，\s]+/).map((s) => s.trim()).filter((s) => /^[A-Za-z_][\w]*$/.test(s));
      };
      const openOnlineTest = (saved, parameterNames) => {
        const groupPath = saved.groupPath || "/ai";
        const relativePath = saved.requestPath || joinRequestPath(groupPath, saved.path);
        const names = parameterNames && parameterNames.length ? parameterNames : parseParamNames(saved.parameters);
        testForm.value = {
          id: saved.id,
          name: saved.name,
          method: saved.method || "GET",
          relativePath,
          displayUrl: displayUrl(relativePath),
          params: names.map((name) => ({ name, value: "" })),
          running: false,
          status: null,
          error: false,
          responseText: null
        };
      };
      const submitCreate = () => {
        const form = createForm.value;
        if (!form || form.saving)
          return;
        if (!form.name || !String(form.name).trim() || !form.path || !String(form.path).trim()) {
          props.modal.alert("\u8BF7\u586B\u5199\u540D\u79F0\u548C\u8DEF\u5F84");
          return;
        }
        form.saving = true;
        const parameterNames = parseParamNames(form.parameters);
        props.request.sendJson("/ai/create", {
          name: form.name,
          path: form.path,
          method: form.method,
          parameters: form.parameters,
          script: form.script
        }).success((saved) => {
          createForm.value = null;
          props.bus.$emit("load-resources");
          notify("\u5DF2\u65B0\u5EFA " + (saved.groupName || "AI\u751F\u6210") + "/" + saved.name + "  " + saved.method + " " + saved.path);
          openOnlineTest(saved, parameterNames);
        }).exception((code, message) => {
          form.saving = false;
          props.modal.alert(message || "\u65B0\u5EFA\u63A5\u53E3\u5931\u8D25", "\u65B0\u5EFA\u63A5\u53E3");
        }).error(() => {
          form.saving = false;
          props.modal.alert("\u65B0\u5EFA\u63A5\u53E3\u5931\u8D25", "\u65B0\u5EFA\u63A5\u53E3");
        }).end(() => {
          if (createForm.value === form) {
            form.saving = false;
          }
        });
      };
      const formatTestResponse = (data) => {
        if (data == null)
          return "";
        if (typeof data === "string")
          return data;
        try {
          return JSON.stringify(data, null, 2);
        } catch (e) {
          return String(data);
        }
      };
      const submitOnlineTest = () => {
        const form = testForm.value;
        if (!form || form.running)
          return;
        form.running = true;
        form.status = "\u8BF7\u6C42\u4E2D\u2026";
        form.error = false;
        form.responseText = null;
        const params = {};
        form.params.forEach((p) => {
          params[p.name] = p.value;
        });
        runApiOnlineTest({
          id: form.id,
          method: form.method,
          relativePath: form.relativePath,
          params
        }).then((resp) => {
          const status = resp && resp.status;
          const data = resp && resp.data;
          form.status = "HTTP " + status;
          form.error = !(status >= 200 && status < 300);
          form.responseText = formatTestResponse(data);
          notify(form.error ? "\u8BF7\u6C42\u5931\u8D25 HTTP " + status : "\u8BF7\u6C42\u5B8C\u6210 HTTP " + status, !form.error);
        }).catch((e) => {
          form.status = e && e.message || "\u8BF7\u6C42\u5931\u8D25";
          form.error = true;
          form.responseText = null;
          notify(form.status, false);
        }).finally(() => {
          form.running = false;
        });
      };
      const renderMarkdown = (content) => {
        if (!content)
          return "";
        let html = content.replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;");
        html = html.replace(/```(?:magicscript|ms|java|sql|json|javascript|js)?\s*\n?([\s\S]*?)```/g, (match, code) => {
          return `<div class="magic-ai-code-block"><pre><code>${code.trim()}</code></pre></div>`;
        });
        html = html.replace(/`([^`\n]+)`/g, '<code class="magic-ai-inline-code">$1</code>');
        html = html.replace(/\*\*([^*]+)\*\*/g, "<strong>$1</strong>");
        html = html.replace(/^### (.+)$/gm, "<h4>$1</h4>");
        html = html.replace(/^## (.+)$/gm, "<h3>$1</h3>");
        html = html.replace(/^# (.+)$/gm, "<h2>$1</h2>");
        html = html.replace(/^- (.+)$/gm, "<li>$1</li>");
        html = html.replace(/(<li>[\s\S]*?<\/li>)/g, "<ul>$1</ul>");
        html = html.replace(/<\/ul>\s*<ul>/g, "");
        html = html.replace(/\n/g, "<br/>");
        return html;
      };
      __expose({ visible });
      return (_ctx, _cache) => {
        const _component_magic_icon = vue.resolveComponent("magic-icon");
        return vue.openBlock(), vue.createBlock(vue.Teleport, {
          to: popupHost.value || ".magic-editor"
        }, [
          visible.value ? (vue.openBlock(), vue.createElementBlock("div", {
            key: 0,
            class: vue.normalizeClass(["magic-ai-panel", { "magic-ai-panel--window": popupHost.value }]),
            style: vue.normalizeStyle(panelStyle.value)
          }, [
            !popupHost.value ? (vue.openBlock(), vue.createElementBlock("div", {
              key: 0,
              class: "magic-ai-resize",
              onMousedown: vue.withModifiers(startResize, ["prevent"])
            }, null, 32)) : vue.createCommentVNode("", true),
            vue.createElementVNode("div", _hoisted_1$1, [
              _cache[17] || (_cache[17] = vue.createElementVNode("div", { class: "magic-ai-header-left" }, [
                vue.createElementVNode("span", { class: "magic-ai-header-icon" }, [
                  vue.createElementVNode("svg", {
                    viewBox: "0 0 24 24",
                    width: "16",
                    height: "16",
                    fill: "none",
                    stroke: "currentColor",
                    "stroke-width": "2",
                    "stroke-linecap": "round",
                    "stroke-linejoin": "round"
                  }, [
                    vue.createElementVNode("path", { d: "M12 2a4 4 0 0 1 4 4v1a3 3 0 0 1 3 3v1a2 2 0 0 1-2 2h-1l-2 5H10l-2-5H7a2 2 0 0 1-2-2v-1a3 3 0 0 1 3-3V6a4 4 0 0 1 4-4z" }),
                    vue.createElementVNode("circle", {
                      cx: "9",
                      cy: "9",
                      r: "1"
                    }),
                    vue.createElementVNode("circle", {
                      cx: "15",
                      cy: "9",
                      r: "1"
                    })
                  ])
                ]),
                vue.createElementVNode("span", { class: "magic-ai-header-title" }, "AI Coding \u52A9\u624B")
              ], -1)),
              vue.createElementVNode("div", _hoisted_2, [
                vue.createElementVNode("button", {
                  class: "magic-ai-header-btn",
                  onClick: newChat
                }, "\u65B0\u5BF9\u8BDD"),
                vue.createElementVNode("button", {
                  class: "magic-ai-header-btn",
                  onClick: _cache[0] || (_cache[0] = ($event) => showHistory.value = !showHistory.value)
                }, "\u5386\u53F2"),
                vue.createElementVNode("button", {
                  class: "magic-ai-header-btn",
                  onClick: diagnoseError
                }, "\u8BCA\u65AD"),
                vue.createElementVNode("button", {
                  class: "magic-ai-header-btn",
                  onClick: toggleWindow
                }, vue.toDisplayString(popupHost.value ? "\u6536\u56DE" : "\u72EC\u7ACB\u7A97\u53E3"), 1),
                vue.createElementVNode("span", {
                  class: "magic-ai-close",
                  onClick: onClose
                }, [
                  vue.createVNode(_component_magic_icon, { icon: "close" })
                ])
              ])
            ]),
            createForm.value ? (vue.openBlock(), vue.createElementBlock("div", _hoisted_3, [
              vue.createElementVNode("div", _hoisted_4, [
                _cache[19] || (_cache[19] = vue.createElementVNode("div", { class: "magic-ai-create-title" }, "\u65B0\u5EFA\u63A5\u53E3", -1)),
                _cache[20] || (_cache[20] = vue.createElementVNode("label", null, "\u540D\u79F0", -1)),
                vue.withDirectives(vue.createElementVNode("input", {
                  "onUpdate:modelValue": _cache[1] || (_cache[1] = ($event) => createForm.value.name = $event)
                }, null, 512), [
                  [vue.vModelText, createForm.value.name]
                ]),
                _cache[21] || (_cache[21] = vue.createElementVNode("label", null, "\u8DEF\u5F84", -1)),
                vue.withDirectives(vue.createElementVNode("input", {
                  "onUpdate:modelValue": _cache[2] || (_cache[2] = ($event) => createForm.value.path = $event)
                }, null, 512), [
                  [vue.vModelText, createForm.value.path]
                ]),
                _cache[22] || (_cache[22] = vue.createElementVNode("label", null, "\u65B9\u6CD5", -1)),
                vue.withDirectives(vue.createElementVNode("select", {
                  "onUpdate:modelValue": _cache[3] || (_cache[3] = ($event) => createForm.value.method = $event)
                }, [..._cache[18] || (_cache[18] = [
                  vue.createElementVNode("option", null, "GET", -1),
                  vue.createElementVNode("option", null, "POST", -1),
                  vue.createElementVNode("option", null, "PUT", -1),
                  vue.createElementVNode("option", null, "DELETE", -1)
                ])], 512), [
                  [vue.vModelSelect, createForm.value.method]
                ]),
                _cache[23] || (_cache[23] = vue.createElementVNode("label", null, "\u53C2\u6570", -1)),
                vue.withDirectives(vue.createElementVNode("input", {
                  "onUpdate:modelValue": _cache[4] || (_cache[4] = ($event) => createForm.value.parameters = $event),
                  placeholder: "\u591A\u4E2A\u53C2\u6570\u7528\u9017\u53F7\u5206\u9694\uFF0C\u4F8B\u5982 dnum"
                }, null, 512), [
                  [vue.vModelText, createForm.value.parameters]
                ]),
                _cache[24] || (_cache[24] = vue.createElementVNode("div", { class: "magic-ai-create-hint" }, "\u4FDD\u5B58\u4E3A\u672C\u5730\u65B0\u6587\u4EF6\uFF0C\u4E0D\u4F1A\u8986\u76D6\u5F53\u524D\u6253\u5F00\u7684\u63A5\u53E3\u3002\u811A\u672C\u91CC\u7684 #{\u53C2\u6570} \u4F1A\u81EA\u52A8\u586B\u5230\u8FD9\u91CC\u3002", -1)),
                vue.createElementVNode("div", _hoisted_5, [
                  vue.createElementVNode("button", {
                    type: "button",
                    class: "magic-ai-create-save",
                    onClick: submitCreate,
                    disabled: createForm.value.saving
                  }, "\u4FDD\u5B58", 8, _hoisted_6),
                  vue.createElementVNode("button", {
                    type: "button",
                    class: "magic-ai-create-cancel",
                    onClick: _cache[5] || (_cache[5] = ($event) => createForm.value = null)
                  }, "\u53D6\u6D88")
                ])
              ])
            ])) : vue.createCommentVNode("", true),
            testForm.value ? (vue.openBlock(), vue.createElementBlock("div", _hoisted_7, [
              vue.createElementVNode("div", _hoisted_8, [
                _cache[25] || (_cache[25] = vue.createElementVNode("div", { class: "magic-ai-create-title" }, "\u5728\u7EBF\u6D4B\u8BD5", -1)),
                _cache[26] || (_cache[26] = vue.createElementVNode("label", null, "\u65B9\u6CD5", -1)),
                vue.createElementVNode("input", {
                  value: testForm.value.method,
                  readonly: ""
                }, null, 8, _hoisted_9),
                _cache[27] || (_cache[27] = vue.createElementVNode("label", null, "\u8BF7\u6C42\u8DEF\u5F84", -1)),
                vue.createElementVNode("input", {
                  value: testForm.value.displayUrl,
                  readonly: "",
                  class: "magic-ai-create-path"
                }, null, 8, _hoisted_10),
                _cache[28] || (_cache[28] = vue.createElementVNode("label", null, "\u53C2\u6570", -1)),
                !testForm.value.params.length ? (vue.openBlock(), vue.createElementBlock("div", _hoisted_11, "\u6B64\u63A5\u53E3\u6CA1\u6709\u58F0\u660E\u53C2\u6570")) : vue.createCommentVNode("", true),
                (vue.openBlock(true), vue.createElementBlock(vue.Fragment, null, vue.renderList(testForm.value.params, (param) => {
                  return vue.openBlock(), vue.createElementBlock("div", {
                    key: param.name,
                    class: "magic-ai-test-param"
                  }, [
                    vue.createElementVNode("span", _hoisted_12, vue.toDisplayString(param.name), 1),
                    vue.withDirectives(vue.createElementVNode("input", {
                      "onUpdate:modelValue": ($event) => param.value = $event,
                      placeholder: param.name
                    }, null, 8, _hoisted_13), [
                      [vue.vModelText, param.value]
                    ])
                  ]);
                }), 128)),
                _cache[29] || (_cache[29] = vue.createElementVNode("div", { class: "magic-ai-create-hint" }, "\u5BF9 magic-api.prefix + \u5206\u7EC4\u8DEF\u5F84\u53D1\u771F\u5B9E HTTP \u8BF7\u6C42\uFF08\u542B Magic-Request-* \u8C03\u8BD5\u5934\uFF09\u3002\u300C\u9501\u5B9A\u300D\u53EA\u662F\u8D44\u6E90\u4E0D\u53EF\u7F16\u8F91\uFF1B\u300C\u8FDC\u7A0B\u63A8\u9001\u300D\u624D\u662F\u628A\u63A5\u53E3\u540C\u6B65\u5230\u8FDC\u7AEF\u73AF\u5883\uFF08\u672C\u9762\u677F\u4E0D\u63D0\u4F9B\u63A8\u9001\uFF09\u3002", -1)),
                vue.createElementVNode("div", _hoisted_14, [
                  vue.createElementVNode("button", {
                    type: "button",
                    class: "magic-ai-create-save",
                    onClick: submitOnlineTest,
                    disabled: testForm.value.running
                  }, vue.toDisplayString(testForm.value.running ? "\u8BF7\u6C42\u4E2D\u2026" : "\u53D1\u9001\u8BF7\u6C42"), 9, _hoisted_15),
                  vue.createElementVNode("button", {
                    type: "button",
                    class: "magic-ai-create-cancel",
                    onClick: _cache[6] || (_cache[6] = ($event) => testForm.value = null),
                    disabled: testForm.value.running
                  }, "\u5173\u95ED", 8, _hoisted_16)
                ]),
                testForm.value.status ? (vue.openBlock(), vue.createElementBlock("div", {
                  key: 1,
                  class: vue.normalizeClass(["magic-ai-test-status", { "magic-ai-test-status--error": testForm.value.error }])
                }, vue.toDisplayString(testForm.value.status), 3)) : vue.createCommentVNode("", true),
                testForm.value.responseText != null ? (vue.openBlock(), vue.createElementBlock("pre", _hoisted_17, vue.toDisplayString(testForm.value.responseText), 1)) : vue.createCommentVNode("", true)
              ])
            ])) : vue.createCommentVNode("", true),
            showHistory.value ? (vue.openBlock(), vue.createElementBlock("div", {
              key: 3,
              class: "magic-ai-history",
              onScroll: _cache[10] || (_cache[10] = ($event) => historyMenu.value = null)
            }, [
              sessions.value.length === 0 ? (vue.openBlock(), vue.createElementBlock("div", _hoisted_18, "\u8FD8\u6CA1\u6709\u5386\u53F2\u4F1A\u8BDD")) : vue.createCommentVNode("", true),
              (vue.openBlock(true), vue.createElementBlock(vue.Fragment, null, vue.renderList(sessions.value, (session) => {
                return vue.openBlock(), vue.createElementBlock("div", {
                  key: session.id,
                  class: "magic-ai-history-item",
                  onContextmenu: vue.withModifiers(($event) => openHistoryMenu($event, session), ["prevent"])
                }, [
                  editingId.value === session.id ? vue.withDirectives((vue.openBlock(), vue.createElementBlock("input", {
                    key: 0,
                    ref_for: true,
                    ref_key: "renameInput",
                    ref: renameInput,
                    class: "magic-ai-history-input",
                    "onUpdate:modelValue": _cache[7] || (_cache[7] = ($event) => editingTitle.value = $event),
                    maxlength: "40",
                    onClick: _cache[8] || (_cache[8] = vue.withModifiers(() => {
                    }, ["stop"])),
                    onKeydown: [
                      vue.withKeys(vue.withModifiers(($event) => saveTitle(session), ["prevent"]), ["enter"]),
                      _cache[9] || (_cache[9] = vue.withKeys(vue.withModifiers(($event) => editingId.value = null, ["prevent"]), ["esc"]))
                    ],
                    onBlur: ($event) => saveTitle(session)
                  }, null, 40, _hoisted_20)), [
                    [vue.vModelText, editingTitle.value]
                  ]) : (vue.openBlock(), vue.createElementBlock("button", {
                    key: 1,
                    type: "button",
                    class: "magic-ai-history-title",
                    onClick: ($event) => openSession(session)
                  }, vue.toDisplayString(session.title), 9, _hoisted_21))
                ], 40, _hoisted_19);
              }), 128))
            ], 32)) : vue.createCommentVNode("", true),
            historyMenu.value ? (vue.openBlock(), vue.createElementBlock("div", {
              key: 4,
              class: "magic-ai-history-menu",
              style: vue.normalizeStyle({ left: historyMenu.value.x + "px", top: historyMenu.value.y + "px" }),
              onClick: _cache[11] || (_cache[11] = vue.withModifiers(() => {
              }, ["stop"])),
              onContextmenu: _cache[12] || (_cache[12] = vue.withModifiers(() => {
              }, ["prevent"]))
            }, [
              vue.createElementVNode("button", {
                type: "button",
                onClick: renameFromMenu
              }, "\u4FEE\u6539\u540D\u79F0"),
              vue.createElementVNode("button", {
                type: "button",
                class: "magic-ai-history-menu-danger",
                onClick: deleteFromMenu
              }, "\u5220\u9664")
            ], 36)) : vue.createCommentVNode("", true),
            vue.createElementVNode("div", _hoisted_22, [
              vue.createElementVNode("div", {
                class: "magic-ai-messages",
                ref_key: "messagesContainer",
                ref: messagesContainer
              }, [
                messages.value.length === 0 ? (vue.openBlock(), vue.createElementBlock("div", _hoisted_23, [
                  _cache[31] || (_cache[31] = vue.createElementVNode("div", { class: "magic-ai-welcome-icon-wrap" }, [
                    vue.createElementVNode("svg", {
                      class: "magic-ai-welcome-svg",
                      viewBox: "0 0 64 64",
                      width: "52",
                      height: "52",
                      fill: "none"
                    }, [
                      vue.createElementVNode("defs", null, [
                        vue.createElementVNode("linearGradient", {
                          id: "aiGrad",
                          x1: "0",
                          y1: "0",
                          x2: "64",
                          y2: "64",
                          gradientUnits: "userSpaceOnUse"
                        }, [
                          vue.createElementVNode("stop", {
                            offset: "0%",
                            "stop-color": "#5b7ee5"
                          }),
                          vue.createElementVNode("stop", {
                            offset: "100%",
                            "stop-color": "#4da6e8"
                          })
                        ])
                      ]),
                      vue.createElementVNode("rect", {
                        rx: "16",
                        width: "64",
                        height: "64",
                        fill: "url(#aiGrad)",
                        opacity: "0.12"
                      }),
                      vue.createElementVNode("path", {
                        d: "M32 14a8 8 0 0 1 8 8v2a6 6 0 0 1 6 6v2a4 4 0 0 1-4 4h-2l-4 10h-8l-4-10h-2a4 4 0 0 1-4-4v-2a6 6 0 0 1 6-6v-2a8 8 0 0 1 8-8z",
                        stroke: "url(#aiGrad)",
                        "stroke-width": "2.5",
                        fill: "none"
                      }),
                      vue.createElementVNode("circle", {
                        cx: "26",
                        cy: "26",
                        r: "2",
                        fill: "#5b7ee5"
                      }),
                      vue.createElementVNode("circle", {
                        cx: "38",
                        cy: "26",
                        r: "2",
                        fill: "#4da6e8"
                      }),
                      vue.createElementVNode("path", {
                        d: "M28 31c1.5 2 6.5 2 8 0",
                        stroke: "url(#aiGrad)",
                        "stroke-width": "2",
                        "stroke-linecap": "round",
                        fill: "none"
                      })
                    ])
                  ], -1)),
                  _cache[32] || (_cache[32] = vue.createElementVNode("div", { class: "magic-ai-welcome-title" }, "AI Coding \u52A9\u624B", -1)),
                  _cache[33] || (_cache[33] = vue.createElementVNode("div", { class: "magic-ai-welcome-desc" }, "\u6211\u53EF\u4EE5\u5E2E\u4F60\u6309\u7167 magic-api \u811A\u672C\u8BED\u6CD5\u751F\u6210\u4EE3\u7801\uFF0C\u8BF7\u63CF\u8FF0\u4F60\u7684\u9700\u6C42\u3002", -1)),
                  vue.createElementVNode("div", _hoisted_24, [
                    (vue.openBlock(), vue.createElementBlock(vue.Fragment, null, vue.renderList(suggestions, (s) => {
                      return vue.createElementVNode("div", {
                        class: "magic-ai-suggestion",
                        key: s,
                        onClick: ($event) => sendSuggestion(s)
                      }, [
                        _cache[30] || (_cache[30] = vue.createElementVNode("span", { class: "magic-ai-suggestion-icon" }, [
                          vue.createElementVNode("svg", {
                            viewBox: "0 0 16 16",
                            width: "14",
                            height: "14",
                            fill: "none",
                            stroke: "currentColor",
                            "stroke-width": "1.5",
                            "stroke-linecap": "round"
                          }, [
                            vue.createElementVNode("path", { d: "M6 3l5 5-5 5" })
                          ])
                        ], -1)),
                        vue.createElementVNode("span", null, vue.toDisplayString(s), 1)
                      ], 8, _hoisted_25);
                    }), 64))
                  ])
                ])) : (vue.openBlock(), vue.createElementBlock(vue.Fragment, { key: 1 }, [
                  (vue.openBlock(true), vue.createElementBlock(vue.Fragment, null, vue.renderList(messages.value, (msg, index2) => {
                    return vue.openBlock(), vue.createElementBlock("div", {
                      key: index2,
                      class: vue.normalizeClass(["magic-ai-message", msg.role === "user" ? "magic-ai-message--user" : "magic-ai-message--assistant"])
                    }, [
                      vue.createElementVNode("div", _hoisted_26, [
                        msg.role === "user" ? (vue.openBlock(), vue.createElementBlock("span", _hoisted_27, [..._cache[34] || (_cache[34] = [
                          vue.createElementVNode("svg", {
                            viewBox: "0 0 20 20",
                            width: "16",
                            height: "16",
                            fill: "currentColor"
                          }, [
                            vue.createElementVNode("path", { d: "M10 10a4 4 0 1 0 0-8 4 4 0 0 0 0 8zm-7 8a7 7 0 0 1 14 0H3z" })
                          ], -1)
                        ])])) : (vue.openBlock(), vue.createElementBlock("span", _hoisted_28, [..._cache[35] || (_cache[35] = [
                          vue.createElementVNode("svg", {
                            viewBox: "0 0 20 20",
                            width: "16",
                            height: "16",
                            fill: "none",
                            stroke: "currentColor",
                            "stroke-width": "1.5",
                            "stroke-linecap": "round",
                            "stroke-linejoin": "round"
                          }, [
                            vue.createElementVNode("path", { d: "M10 3a3.5 3.5 0 0 1 3.5 3.5V8A2.5 2.5 0 0 1 16 10.5V12a2 2 0 0 1-2 2h-.5L12 17H8l-1.5-3H6a2 2 0 0 1-2-2v-1.5A2.5 2.5 0 0 1 6.5 8v-1.5A3.5 3.5 0 0 1 10 3z" }),
                            vue.createElementVNode("circle", {
                              cx: "8",
                              cy: "9",
                              r: "0.8",
                              fill: "currentColor"
                            }),
                            vue.createElementVNode("circle", {
                              cx: "12",
                              cy: "9",
                              r: "0.8",
                              fill: "currentColor"
                            })
                          ], -1)
                        ])]))
                      ]),
                      vue.createElementVNode("div", {
                        class: vue.normalizeClass(["magic-ai-message-body", msg.queryResult ? "magic-ai-message-body--result" : ""])
                      }, [
                        vue.createElementVNode("div", _hoisted_29, [
                          msg.role === "assistant" ? (vue.openBlock(), vue.createElementBlock("div", {
                            key: 0,
                            innerHTML: renderMarkdown(msg.content)
                          }, null, 8, _hoisted_30)) : (vue.openBlock(), vue.createElementBlock("div", _hoisted_31, vue.toDisplayString(msg.content), 1)),
                          streaming.value && msg.role === "assistant" && index2 === messages.value.length - 1 ? (vue.openBlock(), vue.createElementBlock("span", _hoisted_32, "\u258D")) : vue.createCommentVNode("", true)
                        ]),
                        msg.role === "assistant" && !streaming.value && (extractCode(msg.content) || isApiDoc(msg.content)) ? (vue.openBlock(), vue.createElementBlock("div", _hoisted_33, [
                          extractCode(msg.content) ? (vue.openBlock(), vue.createElementBlock(vue.Fragment, { key: 0 }, [
                            vue.createElementVNode("button", {
                              class: "magic-ai-btn magic-ai-btn--insert",
                              onClick: ($event) => insertCode(extractCode(msg.content))
                            }, [..._cache[36] || (_cache[36] = [
                              vue.createElementVNode("svg", {
                                viewBox: "0 0 16 16",
                                width: "12",
                                height: "12",
                                fill: "none",
                                stroke: "currentColor",
                                "stroke-width": "2",
                                "stroke-linecap": "round"
                              }, [
                                vue.createElementVNode("path", { d: "M8 3v10M3 8h10" })
                              ], -1),
                              vue.createTextVNode(" \u63D2\u5165\u4EE3\u7801 ", -1)
                            ])], 8, _hoisted_34),
                            vue.createElementVNode("button", {
                              class: "magic-ai-btn magic-ai-btn--replace",
                              onClick: ($event) => replaceCode(extractCode(msg.content))
                            }, [..._cache[37] || (_cache[37] = [
                              vue.createElementVNode("svg", {
                                viewBox: "0 0 16 16",
                                width: "12",
                                height: "12",
                                fill: "none",
                                stroke: "currentColor",
                                "stroke-width": "2",
                                "stroke-linecap": "round"
                              }, [
                                vue.createElementVNode("path", { d: "M2 8h12M12 4l4 4-4 4" })
                              ], -1),
                              vue.createTextVNode(" \u66FF\u6362\u4EE3\u7801 ", -1)
                            ])], 8, _hoisted_35),
                            vue.createElementVNode("button", {
                              class: "magic-ai-btn magic-ai-btn--copy",
                              onClick: ($event) => copyCode(extractCode(msg.content))
                            }, [..._cache[38] || (_cache[38] = [
                              vue.createElementVNode("svg", {
                                viewBox: "0 0 16 16",
                                width: "12",
                                height: "12",
                                fill: "none",
                                stroke: "currentColor",
                                "stroke-width": "1.5",
                                "stroke-linecap": "round"
                              }, [
                                vue.createElementVNode("rect", {
                                  x: "5",
                                  y: "5",
                                  width: "9",
                                  height: "9",
                                  rx: "1.5"
                                }),
                                vue.createElementVNode("path", { d: "M5 11H3.5A1.5 1.5 0 0 1 2 9.5v-7A1.5 1.5 0 0 1 3.5 1h7A1.5 1.5 0 0 1 12 2.5V5" })
                              ], -1),
                              vue.createTextVNode(" \u590D\u5236 ", -1)
                            ])], 8, _hoisted_36),
                            vue.createElementVNode("button", {
                              class: "magic-ai-btn magic-ai-btn--create",
                              onClick: ($event) => createApi(extractCode(msg.content))
                            }, " \u65B0\u5EFA\u63A5\u53E3 ", 8, _hoisted_37),
                            vue.createElementVNode("button", {
                              class: "magic-ai-btn magic-ai-btn--run",
                              onClick: ($event) => runQuery(msg, extractCode(msg.content)),
                              disabled: msg.querying
                            }, " \u6267\u884C\u67E5\u8BE2 ", 8, _hoisted_38),
                            isReadQuery(extractCode(msg.content)) ? (vue.openBlock(), vue.createElementBlock("button", {
                              key: 0,
                              class: "magic-ai-btn magic-ai-btn--copy",
                              onClick: ($event) => exportQuery(msg, extractCode(msg.content)),
                              disabled: msg.exporting
                            }, " \u5BFC\u51FA\u6570\u636E ", 8, _hoisted_39)) : vue.createCommentVNode("", true)
                          ], 64)) : vue.createCommentVNode("", true),
                          isApiDoc(msg.content) ? (vue.openBlock(), vue.createElementBlock("button", {
                            key: 1,
                            class: "magic-ai-btn magic-ai-btn--copy",
                            onClick: ($event) => exportDoc(msg.content)
                          }, " \u5BFC\u51FA\u6587\u6863 ", 8, _hoisted_40)) : vue.createCommentVNode("", true)
                        ])) : vue.createCommentVNode("", true),
                        msg.querying ? (vue.openBlock(), vue.createElementBlock("div", _hoisted_41, "\u6B63\u5728\u67E5\u8BE2...")) : vue.createCommentVNode("", true),
                        msg.exporting ? (vue.openBlock(), vue.createElementBlock("div", _hoisted_42, "\u6B63\u5728\u5BFC\u51FA...")) : vue.createCommentVNode("", true),
                        msg.queryError ? (vue.openBlock(), vue.createElementBlock("div", _hoisted_43, vue.toDisplayString(msg.queryError), 1)) : vue.createCommentVNode("", true),
                        msg.exportError ? (vue.openBlock(), vue.createElementBlock("div", _hoisted_44, vue.toDisplayString(msg.exportError), 1)) : vue.createCommentVNode("", true),
                        msg.queryResult ? (vue.openBlock(), vue.createElementBlock("div", _hoisted_45, [
                          (vue.openBlock(true), vue.createElementBlock(vue.Fragment, null, vue.renderList(querySections(msg.queryResult), (section, sectionIndex) => {
                            return vue.openBlock(), vue.createElementBlock("div", {
                              key: sectionIndex,
                              class: "magic-ai-query-section"
                            }, [
                              sectionKind(section) === "empty" ? (vue.openBlock(), vue.createElementBlock("div", _hoisted_46, vue.toDisplayString(section.name || "\u7ED3\u679C") + "\uFF1A\u6CA1\u6709\u6570\u636E", 1)) : sectionKind(section) === "scalar" ? (vue.openBlock(), vue.createElementBlock("div", _hoisted_47, vue.toDisplayString(section.name || "\u7ED3\u679C") + "\uFF1A" + vue.toDisplayString(section.rows[0][0]), 1)) : (vue.openBlock(), vue.createElementBlock(vue.Fragment, { key: 2 }, [
                                vue.createElementVNode("div", _hoisted_48, [
                                  vue.createTextVNode(vue.toDisplayString(section.name || "\u7ED3\u679C") + "\uFF1A" + vue.toDisplayString(section.total) + " \u6761", 1),
                                  section.truncated ? (vue.openBlock(), vue.createElementBlock("span", _hoisted_49, "\uFF0C\u8FD9\u91CC\u663E\u793A\u524D " + vue.toDisplayString(section.rows.length) + " \u6761", 1)) : vue.createCommentVNode("", true)
                                ]),
                                vue.createElementVNode("div", _hoisted_50, [
                                  vue.createElementVNode("table", null, [
                                    vue.createElementVNode("thead", null, [
                                      vue.createElementVNode("tr", null, [
                                        (vue.openBlock(true), vue.createElementBlock(vue.Fragment, null, vue.renderList(section.columns, (col) => {
                                          return vue.openBlock(), vue.createElementBlock("th", { key: col }, vue.toDisplayString(col), 1);
                                        }), 128))
                                      ])
                                    ]),
                                    vue.createElementVNode("tbody", null, [
                                      (vue.openBlock(true), vue.createElementBlock(vue.Fragment, null, vue.renderList(section.rows, (row, rowIndex) => {
                                        return vue.openBlock(), vue.createElementBlock("tr", { key: rowIndex }, [
                                          (vue.openBlock(true), vue.createElementBlock(vue.Fragment, null, vue.renderList(row, (cell, cellIndex) => {
                                            return vue.openBlock(), vue.createElementBlock("td", {
                                              key: cellIndex,
                                              title: cell
                                            }, vue.toDisplayString(cell), 9, _hoisted_51);
                                          }), 128))
                                        ]);
                                      }), 128))
                                    ])
                                  ])
                                ])
                              ], 64))
                            ]);
                          }), 128))
                        ])) : vue.createCommentVNode("", true)
                      ], 2)
                    ], 2);
                  }), 128)),
                  loading.value && !streaming.value ? (vue.openBlock(), vue.createElementBlock("div", _hoisted_52, [..._cache[39] || (_cache[39] = [
                    vue.createElementVNode("div", { class: "magic-ai-message-avatar" }, [
                      vue.createElementVNode("span", null, [
                        vue.createElementVNode("svg", {
                          viewBox: "0 0 20 20",
                          width: "16",
                          height: "16",
                          fill: "none",
                          stroke: "currentColor",
                          "stroke-width": "1.5",
                          "stroke-linecap": "round",
                          "stroke-linejoin": "round"
                        }, [
                          vue.createElementVNode("path", { d: "M10 3a3.5 3.5 0 0 1 3.5 3.5V8A2.5 2.5 0 0 1 16 10.5V12a2 2 0 0 1-2 2h-.5L12 17H8l-1.5-3H6a2 2 0 0 1-2-2v-1.5A2.5 2.5 0 0 1 6.5 8v-1.5A3.5 3.5 0 0 1 10 3z" }),
                          vue.createElementVNode("circle", {
                            cx: "8",
                            cy: "9",
                            r: "0.8",
                            fill: "currentColor"
                          }),
                          vue.createElementVNode("circle", {
                            cx: "12",
                            cy: "9",
                            r: "0.8",
                            fill: "currentColor"
                          })
                        ])
                      ])
                    ], -1),
                    vue.createElementVNode("div", { class: "magic-ai-message-body" }, [
                      vue.createElementVNode("div", { class: "magic-ai-message-content" }, [
                        vue.createElementVNode("div", { class: "magic-ai-loading" }, [
                          vue.createElementVNode("span"),
                          vue.createElementVNode("span"),
                          vue.createElementVNode("span")
                        ])
                      ])
                    ], -1)
                  ])])) : vue.createCommentVNode("", true)
                ], 64))
              ], 512),
              lastError.value ? (vue.openBlock(), vue.createElementBlock("div", _hoisted_53, [
                vue.createElementVNode("div", _hoisted_54, vue.toDisplayString(lastError.value.title || "\u8FD0\u884C\u65E5\u5FD7") + "\uFF1A" + vue.toDisplayString(lastError.value.message), 1),
                vue.createElementVNode("div", _hoisted_55, [
                  vue.createElementVNode("button", {
                    type: "button",
                    onClick: diagnoseError
                  }, "\u8BCA\u65AD"),
                  vue.createElementVNode("button", {
                    type: "button",
                    onClick: _cache[13] || (_cache[13] = ($event) => lastError.value = null)
                  }, "\u5FFD\u7565")
                ])
              ])) : vue.createCommentVNode("", true),
              vue.createElementVNode("div", _hoisted_56, [
                configLoaded.value && selectableProviders.value.length > 0 ? (vue.openBlock(), vue.createElementBlock("div", _hoisted_57, [
                  vue.createElementVNode("div", _hoisted_58, [
                    vue.createElementVNode("select", {
                      class: "magic-ai-select",
                      value: activeProvider.value,
                      onChange: onProviderChange
                    }, [
                      (vue.openBlock(true), vue.createElementBlock(vue.Fragment, null, vue.renderList(selectableProviders.value, (p) => {
                        return vue.openBlock(), vue.createElementBlock("option", {
                          key: p.key,
                          value: p.key
                        }, vue.toDisplayString(p.label), 9, _hoisted_60);
                      }), 128))
                    ], 40, _hoisted_59),
                    _cache[40] || (_cache[40] = vue.createElementVNode("svg", {
                      class: "magic-ai-select-arrow",
                      viewBox: "0 0 12 12",
                      width: "10",
                      height: "10"
                    }, [
                      vue.createElementVNode("path", {
                        d: "M3 5l3 3 3-3",
                        fill: "none",
                        stroke: "currentColor",
                        "stroke-width": "1.5",
                        "stroke-linecap": "round",
                        "stroke-linejoin": "round"
                      })
                    ], -1))
                  ]),
                  vue.createElementVNode("div", _hoisted_61, [
                    vue.createElementVNode("select", {
                      class: "magic-ai-select",
                      value: activeModel.value,
                      onChange: onModelChange
                    }, [
                      (vue.openBlock(true), vue.createElementBlock(vue.Fragment, null, vue.renderList(availableModels.value, (m) => {
                        return vue.openBlock(), vue.createElementBlock("option", {
                          key: m,
                          value: m
                        }, vue.toDisplayString(m), 9, _hoisted_63);
                      }), 128))
                    ], 40, _hoisted_62),
                    _cache[41] || (_cache[41] = vue.createElementVNode("svg", {
                      class: "magic-ai-select-arrow",
                      viewBox: "0 0 12 12",
                      width: "10",
                      height: "10"
                    }, [
                      vue.createElementVNode("path", {
                        d: "M3 5l3 3 3-3",
                        fill: "none",
                        stroke: "currentColor",
                        "stroke-width": "1.5",
                        "stroke-linecap": "round",
                        "stroke-linejoin": "round"
                      })
                    ], -1))
                  ])
                ])) : vue.createCommentVNode("", true),
                focusTable.value ? (vue.openBlock(), vue.createElementBlock("div", _hoisted_64, [
                  vue.createElementVNode("span", null, "\u4E0B\u4E00\u53E5\u5E26\u4E0A\u8868 " + vue.toDisplayString(focusTable.value), 1),
                  vue.createElementVNode("button", {
                    type: "button",
                    onClick: _cache[14] || (_cache[14] = ($event) => focusTable.value = "")
                  }, "\u53D6\u6D88")
                ])) : vue.createCommentVNode("", true),
                vue.createElementVNode("div", _hoisted_65, [
                  vue.createElementVNode("label", _hoisted_66, [
                    vue.withDirectives(vue.createElementVNode("input", {
                      type: "checkbox",
                      "onUpdate:modelValue": _cache[15] || (_cache[15] = ($event) => useCurrentCode.value = $event)
                    }, null, 512), [
                      [vue.vModelCheckbox, useCurrentCode.value]
                    ]),
                    _cache[42] || (_cache[42] = vue.createElementVNode("span", { class: "magic-ai-toggle-text" }, "\u643A\u5E26\u5F53\u524D\u4EE3\u7801\u4E0A\u4E0B\u6587", -1))
                  ]),
                  vue.createElementVNode("button", {
                    class: "magic-ai-clear-btn",
                    onClick: clearMessages,
                    disabled: messages.value.length === 0
                  }, [..._cache[43] || (_cache[43] = [
                    vue.createElementVNode("svg", {
                      viewBox: "0 0 16 16",
                      width: "12",
                      height: "12",
                      fill: "none",
                      stroke: "currentColor",
                      "stroke-width": "1.5",
                      "stroke-linecap": "round"
                    }, [
                      vue.createElementVNode("path", { d: "M2 4h12M5 4V3a1 1 0 0 1 1-1h4a1 1 0 0 1 1 1v1M6 7v5M10 7v5M4 4l1 10h6l1-10" })
                    ], -1),
                    vue.createTextVNode(" \u6E05\u7A7A ", -1)
                  ])], 8, _hoisted_67)
                ]),
                vue.createElementVNode("div", _hoisted_68, [
                  vue.withDirectives(vue.createElementVNode("textarea", {
                    ref_key: "inputRef",
                    ref: inputRef,
                    "onUpdate:modelValue": _cache[16] || (_cache[16] = ($event) => inputText.value = $event),
                    class: "magic-ai-textarea",
                    placeholder: "\u63CF\u8FF0\u4F60\u9700\u8981\u5B9E\u73B0\u7684\u529F\u80FD... Enter \u53D1\u9001\uFF0CShift+Enter \u6362\u884C",
                    onKeydown,
                    disabled: loading.value,
                    rows: "3"
                  }, null, 40, _hoisted_69), [
                    [vue.vModelText, inputText.value]
                  ]),
                  vue.createElementVNode("button", {
                    class: "magic-ai-send-btn",
                    onClick: sendMessage,
                    disabled: loading.value || !inputText.value.trim()
                  }, [..._cache[44] || (_cache[44] = [
                    vue.createElementVNode("svg", {
                      viewBox: "0 0 20 20",
                      width: "18",
                      height: "18",
                      fill: "none",
                      stroke: "currentColor",
                      "stroke-width": "2",
                      "stroke-linecap": "round",
                      "stroke-linejoin": "round"
                    }, [
                      vue.createElementVNode("path", { d: "M4 10l6-6 6 6M10 4v12" })
                    ], -1)
                  ])], 8, _hoisted_70)
                ])
              ])
            ])
          ], 6)) : vue.createCommentVNode("", true)
        ], 8, ["to"]);
      };
    }
  };
  var MagicAiDialog = /* @__PURE__ */ _export_sfc(_sfc_main$1, [["__scopeId", "data-v-5d1323ee"]]);
  var magicSchemaPanel_vue_vue_type_style_index_0_lang = "";
  const _hoisted_1 = { class: "magic-schema-anchor" };
  const _sfc_main = {
    __name: "magic-schema-panel",
    props: {
      bus: Object,
      request: Object,
      modal: Object
    },
    setup(__props) {
      const props = __props;
      const sources = vue.ref([]);
      let loading = null;
      const normalizeKey = (key) => !key || key === "default" ? "default" : key;
      const escapeHtml = (value) => String(value != null ? value : "").replace(/[&<>"]/g, (char) => ({
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        '"': "&quot;"
      })[char]);
      const getBaseURL = () => {
        const path = window.location.pathname;
        const dir = path.endsWith("/") ? path.slice(0, -1) : path.substring(0, path.lastIndexOf("/"));
        return window.location.origin + dir;
      };
      const loadSources = async () => {
        if (sources.value.length) {
          return sources.value;
        }
        if (!loading) {
          const token = localStorage.getItem("magic-token") || "unauthorization";
          loading = fetch(getBaseURL() + "/ai/schema", {
            headers: { "magic-token": token }
          }).then((resp) => resp.json()).then((body) => {
            sources.value = body && body.code === 1 ? body.data || [] : [];
            return sources.value;
          }).catch(() => {
            sources.value = [];
            return sources.value;
          }).finally(() => {
            loading = null;
          });
        }
        return loading;
      };
      const findSource = (item) => sources.value.find((source) => source.key === normalizeKey(item && item.key));
      const renderTree = (source) => {
        if (!source) {
          return '<div class="magic-schema-empty">\u672A\u914D\u7F6E\u8FD9\u4E2A\u6570\u636E\u6E90\uFF0C\u6216\u6CA1\u6709\u8BFB\u5230\u8868</div>';
        }
        if (source.error) {
          return `<div class="magic-schema-empty">${escapeHtml(source.error)}</div>`;
        }
        if (source.keys && source.keys.length && (!source.tables || source.tables.length === 0)) {
          return source.keys.map((key) => `<div class="magic-schema-node magic-schema-leaf"><span class="magic-schema-arrow">\u2022</span><span>${escapeHtml(key)}</span></div>`).join("");
        }
        if (!source.tables || source.tables.length === 0) {
          return '<div class="magic-schema-empty">\u6CA1\u6709\u8868</div>';
        }
        return source.tables.map((table) => {
          const columns = (table.columns || []).map(
            (column) => `<div class="magic-schema-col"><span>${escapeHtml(column.name)}</span><em>${escapeHtml(column.type)}</em></div>`
          ).join("") || '<div class="magic-schema-empty">\u6CA1\u6709\u5B57\u6BB5</div>';
          return `<div class="magic-schema-table">
            <div class="magic-schema-node" data-table>
                <span class="magic-schema-arrow">\u25B6</span><span>${escapeHtml(table.name)}</span>
            </div>
            <div class="magic-schema-cols" style="display:none">${columns}</div>
        </div>`;
        }).join("");
      };
      const bindTree = (box) => {
        box.addEventListener("click", (event) => {
          event.stopPropagation();
          const node = event.target.closest("[data-table]");
          if (!node || !box.contains(node)) {
            return;
          }
          const nameNode = node.querySelector("span:last-child");
          const tableName = nameNode ? nameNode.textContent : "";
          if (tableName && props.bus) {
            props.bus.$emit("ai-focus-table", { key: box.dataset.key || "default", name: tableName });
          }
          const columns = node.nextElementSibling;
          if (!columns) {
            return;
          }
          const open = columns.style.display === "none";
          columns.style.display = open ? "block" : "none";
          const arrow = node.querySelector(".magic-schema-arrow");
          if (arrow) {
            arrow.textContent = open ? "\u25BC" : "\u25B6";
          }
        });
      };
      const setCaret = (li, open) => {
        let caret = li.querySelector(":scope > .magic-schema-caret");
        if (!caret) {
          caret = document.createElement("span");
          caret.className = "magic-schema-caret";
          li.insertBefore(caret, li.firstChild);
        }
        caret.textContent = open ? "\u25BC" : "\u25B6";
      };
      props.bus.$on("datasource-schema-open", async (payload) => {
        const item = payload && payload.item ? payload.item : payload;
        const event = payload && payload.event;
        const target = event && (event.currentTarget || event.target);
        const li = target && target.closest ? target.closest("li") : null;
        if (!li) {
          return;
        }
        const existing = li.querySelector(":scope > .magic-schema-inline");
        if (existing) {
          existing.remove();
          setCaret(li, false);
          return;
        }
        const box = document.createElement("div");
        box.className = "magic-schema-inline";
        box.dataset.key = normalizeKey(item && item.key);
        box.innerHTML = '<div class="magic-schema-empty">\u6B63\u5728\u8BFB\u53D6\u8868\u7ED3\u6784...</div>';
        li.appendChild(box);
        setCaret(li, true);
        bindTree(box);
        await loadSources();
        if (!li.isConnected) {
          return;
        }
        box.innerHTML = renderTree(findSource(item));
      });
      return (_ctx, _cache) => {
        return vue.openBlock(), vue.createElementBlock("span", _hoisted_1);
      };
    }
  };
  if (typeof window !== "undefined") {
    let loadSvg = function() {
      var body = document.body;
      var svgDom = document.getElementById("__svg__icons__dom__1796373059064__");
      if (!svgDom) {
        svgDom = document.createElementNS("http://www.w3.org/2000/svg", "svg");
        svgDom.style.position = "absolute";
        svgDom.style.width = "0";
        svgDom.style.height = "0";
        svgDom.id = "__svg__icons__dom__1796373059064__";
        svgDom.setAttribute("xmlns", "http://www.w3.org/2000/svg");
        svgDom.setAttribute("xmlns:link", "http://www.w3.org/1999/xlink");
      }
      svgDom.innerHTML = '<symbol viewBox="0 0 24 24" fill="none"  id="magic-ai-ai"><defs><linearGradient id="magic-ai-ai_a" x1="0%" y1="0%" x2="100%" y2="100%"><stop offset="0%" stop-color="#83D3E7" /><stop offset="50%" stop-color="#6950BE" /><stop offset="100%" stop-color="#C53B77" /></linearGradient></defs><path d="M512 128c-211.68 0-384 164.32-384 368 0 123.36 62.88 233.44 159.84 297.28l31.52-36C239.04 702.56 192 606.24 192 496c0-168.48 139.04-304 320-304s320 135.52 320 304c0 110.24-47.04 206.56-127.36 261.28l31.52 36A355.565 355.565 0 0 0 896 496c0-203.68-172.32-368-384-368Zm0 128c-145.76 0-256 106.08-256 240 0 90.4 43.68 170.08 114.4 219.36l31.52-36C348.64 640.16 320 570.72 320 496c0-98.08 78.24-176 192-176s192 77.92 192 176c0 74.72-28.64 144.16-81.92 183.36l31.52 36C724.32 666.08 768 586.4 768 496c0-133.92-110.24-240-256-240Zm0 128c-79.36 0-128 52.64-128 112 0 43.36 19.36 84.32 58.24 109.28l31.52-36C446.56 551.2 448 523.04 448 496c0-26.72 25.76-48 64-48 38.24 0 64 21.28 64 48 0 27.04 1.44 55.2-25.76 73.28l31.52 36C620.64 580.32 640 539.36 640 496c0-59.36-48.64-112-128-112Z" fill="url(#magic-ai-ai_a)" /></symbol>';
      body.insertBefore(svgDom, body.firstChild);
    };
    if (document.readyState === "loading") {
      document.addEventListener("DOMContentLoaded", loadSvg);
    } else {
      loadSvg();
    }
  }
  var index = (opt) => {
    const { i18n, bus, request, modal, constants, Message } = opt;
    setRuntime({ constants, Message, bus, request });
    i18n.add("zh-cn", localZhCN);
    i18n.add("en", localEn);
    window.magicEditorBus = bus;
    document.addEventListener("keydown", (e) => {
      if (e.ctrlKey && e.shiftKey && e.key === "A") {
        e.preventDefault();
        bus.$emit("ai-dialog-open");
      }
    });
    return {
      datasources: [{
        type: "ai",
        icon: "ai",
        title: i18n.format("ai.title"),
        name: i18n.format("ai.name"),
        onClick: () => bus.$emit("ai-dialog-open"),
        component: MagicAiDialog
      }, {
        type: "schema",
        embed: true,
        component: _sfc_main
      }]
    };
  };
  return index;
}(Vue);

package com.fengfeng.notebook.data.ai

import kotlinx.serialization.Serializable

enum class LlmPlatform(val label: String, val baseUrl: String) {
    VOLC("火山引擎", "https://ark.cn-beijing.volces.com/api/v3"),
    ALIYUN("阿里云", "https://dashscope.aliyuncs.com/compatible-mode/v1"),
    CUSTOM("自定义", ""),
}

enum class AsrMode(val label: String, val endpoint: String) {
    NONSTREAM(
        "非流式（整段上传）",
        "wss://openspeech.bytedance.com/api/v3/sauc/bigmodel_nostream",
    ),
    STREAM(
        "流式（边说边出字）",
        "wss://openspeech.bytedance.com/api/v3/sauc/bigmodel_async",
    ),
}

@Serializable
data class AiConfig(
    val asrMode: String = "NONSTREAM",
    val asrEndpoint: String = "wss://openspeech.bytedance.com/api/v3/sauc/bigmodel_nostream",
    val asrApiKey: String = "",
    val asrResourceId: String = "volc.seedasr.sauc.duration",
    val llmPlatform: String = "VOLC",
    val llmBaseUrl: String = "https://ark.cn-beijing.volces.com/api/v3",
    val llmApiKey: String = "",
    val modelId: String = DEFAULT_VOLC_MODEL,
    val thinkingEnabled: Boolean = false,
)

/** 火山（豆包）默认模型 */
const val DEFAULT_VOLC_MODEL = "deepseek-v4-1-flash-261017"

/** 识别模式对应的默认端点与资源 ID */
fun defaultAsrEndpoint(mode: String): String =
    if (mode == AsrMode.STREAM.name) AsrMode.STREAM.endpoint else AsrMode.NONSTREAM.endpoint

fun defaultAsrResourceId(mode: String): String = "volc.seedasr.sauc.duration"

/** 平台对应的默认 LLM 地址与模型 */
fun defaultLlmBaseUrl(platform: String): String = when (platform) {
    LlmPlatform.VOLC.name -> LlmPlatform.VOLC.baseUrl
    LlmPlatform.ALIYUN.name -> LlmPlatform.ALIYUN.baseUrl
    else -> ""
}

fun defaultLlmModel(platform: String): String = when (platform) {
    LlmPlatform.VOLC.name -> DEFAULT_VOLC_MODEL
    else -> ""
}

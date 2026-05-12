package com.taobao.coinassistant.service

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.chinese.ChineseTextRecognizerOptions
import com.google.mlkit.vision.text.Text
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import timber.log.Timber

/**
 * 图像识别器
 * 使用 ML Kit 进行 OCR 文字识别，识别淘宝界面中的任务关键词
 */
object ImageRecognizer {
    
    // 任务关键词列表
    private val TASK_KEYWORDS = listOf(
        "领金币", "做任务", "签到", "浏览", "逛一逛", 
        "去兑换", "立即领取", "今日任务", "淘金币", "金币庄园"
    )
    
    // ML Kit 中文文字识别器
    private val recognizer by lazy {
        val options = ChineseTextRecognizerOptions.Builder().build()
        TextRecognition.getClient(options)
    }
    
    /**
     * 识别图片中的文字
     * @param context 上下文
     * @param bitmap 待识别的图片
     * @return 识别结果列表
     */
    suspend fun recognizeText(context: Context, bitmap: Bitmap): List<String> = 
        suspendCancellableCoroutine { continuation ->
            recognizer.process(bitmap)
                .addOnSuccessListener { visionText ->
                    val texts = extractTexts(visionText)
                    Timber.d("${Constants.TAG_IMAGE_RECOGNIZER}: 识别成功，找到 ${texts.size} 个文本")
                    continuation.resume(texts)
                }
                .addOnFailureListener { e ->
                    Timber.e(e, "${Constants.TAG_IMAGE_RECOGNIZER}: 识别失败")
                    continuation.resumeWithException(e)
                }
        }
    
    /**
     * 从 URI 识别图片文字
     * @param context 上下文
     * @param imageUri 图片 URI
     * @return 识别结果列表
     */
    suspend fun recognizeTextFromUri(context: Context, imageUri: Uri): List<String> =
        suspendCancellableCoroutine { continuation ->
            try {
                val inputStream = context.contentResolver.openInputStream(imageUri)
                val bitmap = BitmapFactory.decodeStream(inputStream)
                inputStream?.close()
                
                if (bitmap == null) {
                    continuation.resume(emptyList())
                    return@suspendCancellableCoroutine
                }
                
                recognizer.process(bitmap)
                    .addOnSuccessListener { visionText ->
                        val texts = extractTexts(visionText)
                        Timber.d("${Constants.TAG_IMAGE_RECOGNIZER}: URI识别成功，找到 ${texts.size} 个文本")
                        continuation.resume(texts)
                    }
                    .addOnFailureListener { e ->
                        Timber.e(e, "${Constants.TAG_IMAGE_RECOGNIZER}: URI识别失败")
                        continuation.resumeWithException(e)
                    }
            } catch (e: Exception) {
                Timber.e(e, "${Constants.TAG_IMAGE_RECOGNIZER}: 读取图片失败")
                continuation.resumeWithException(e)
            }
        }
    
    /**
     * 检测是否包含任务关键词
     * @param recognizedTexts 已识别的文字列表
     * @return 匹配到的关键词列表
     */
    fun findTaskKeywords(recognizedTexts: List<String>): List<String> {
        val matchedKeywords = mutableListOf<String>()
        
        for (text in recognizedTexts) {
            for (keyword in TASK_KEYWORDS) {
                if (text.contains(keyword)) {
                    matchedKeywords.add(keyword)
                    Timber.d("${Constants.TAG_IMAGE_RECOGNIZER}: 匹配到关键词: $keyword")
                }
            }
        }
        
        return matchedKeywords.distinct()
    }
    
    /**
     * 判断是否包含任务入口
     * @param recognizedTexts 已识别的文字列表
     * @return 是否包含任务入口
     */
    fun hasTaskEntry(recognizedTexts: List<String>): Boolean {
        return findTaskKeywords(recognizedTexts).isNotEmpty()
    }
    
    /**
     * 提取识别结果中的所有文本
     * @param visionText ML Kit 识别结果
     * @return 文本列表
     */
    private fun extractTexts(visionText: Text): List<String> {
        val texts = mutableListOf<String>()
        
        // 提取所有文本块
        for (block in visionText.textBlocks) {
            texts.add(block.text)
            
            // 提取文本行
            for (line in block.lines) {
                texts.add(line.text)
                
                // 提取文本元素
                for (element in line.elements) {
                    texts.add(element.text)
                }
            }
        }
        
        return texts
    }
    
    /**
     * 释放识别器资源
     */
    fun release() {
        recognizer.close()
        Timber.d("${Constants.TAG_IMAGE_RECOGNIZER}: 识别器已释放")
    }
}

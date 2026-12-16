package com.example.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.example.data.WorkerEntity

object WorkerActions {
    fun dialWorker(context: Context, phone: String) {
        val cleaned = phone.trim()
        if (cleaned.isEmpty()) return
        val intent = Intent(Intent.ACTION_DIAL).apply {
            data = Uri.parse("tel:${Uri.encode(cleaned)}")
        }
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, "لا يوجد تطبيق اتصال متاح", Toast.LENGTH_SHORT).show()
        }
    }

    fun messageWorker(context: Context, phone: String, workerName: String) {
        val cleaned = phone.trim()
        if (cleaned.isEmpty()) return
        val smsIntent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("smsto:${Uri.encode(cleaned)}")
            putExtra("sms_body", "السلام عليكم $workerName، بخصوص شغل عبر تطبيق فزعة")
        }
        try {
            context.startActivity(smsIntent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, "لا يوجد تطبيق رسائل متاح", Toast.LENGTH_SHORT).show()
        }
    }

    fun shareWorkerCard(context: Context, worker: WorkerEntity) {
        val areaText = if (worker.cityOrArea.isNotBlank()) "المنطقة: ${worker.cityOrArea}\n" else ""
        val rateText = if (worker.rateNote.isNotBlank()) "التسعيرة: ${worker.rateNote}\n" else ""
        val shareBody = buildString {
            append("بطاقة صنايعي من تطبيق فزعة\n")
            append("الاسم: ${worker.name}\n")
            append("التخصص: ${worker.trade.titleAr}\n")
            append("الجوال: ${worker.phone}\n")
            append(areaText)
            append(rateText)
            append("التقييم: ${worker.rating}/5 نجوم")
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "${worker.name} - ${worker.trade.titleAr}")
            putExtra(Intent.EXTRA_TEXT, shareBody)
        }
        try {
            context.startActivity(Intent.createChooser(intent, "مشاركة بيانات الصنايعي"))
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, "تعذرت المشاركة على هذا الجهاز", Toast.LENGTH_SHORT).show()
        }
    }
}

package com.github.user.soilitouraplication.data.catalog

import com.github.user.soilitouraplication.data.model.BilingualText
import com.github.user.soilitouraplication.data.model.CampaignArticle
import com.github.user.soilitouraplication.data.model.FaqEntry

object AgronomyContent {
    private fun t(id: String, en: String) = BilingualText(id, en)

    val campaigns: List<CampaignArticle> = listOf(
        CampaignArticle(
            id = "biochar-tropical-soil",
            title = t(
                "Biochar & Kompos: Kunci Memulihkan Tanah Tropis Masam",
                "Biochar & Compost: Restoring Acidic Tropical Soils"
            ),
            summary = t(
                "Pelajari bagaimana arang hayati sekam padi meningkatkan retensi hara hingga 40% pada tanah laterit dan gambut.",
                "Discover how rice-husk biochar boosts nutrient retention by up to 40% in acidic laterite and peatlands."
            ),
            body = t(
                "Tanah tropis seperti laterit dan gambut sering menghadapi pencucian hara ekstrem akibat curah hujan tinggi. Pencampuran biochar (arang sekam) dengan kompos matang menciptakan pori mikro yang menjadi rumah bagi mikroba baik sekaligus mengikat kalium dan fosfor.\n\nLangkah Praktis:\n1. Campurkan biochar dengan kompos atau pupuk kandang (rasio 1:3) dan diamkan 7–14 hari agar bermuatan hara.\n2. Aplikasikan 2–4 ton/ha di jalur bedengan sebelum tanam.\n3. Padukan dengan kapur dolomit bila pH di bawah 5.5.\n\nHasilnya, kelembaban tanah lebih stabil pada musim kemarau dan efisiensi pupuk NPK meningkat signifikan.",
                "Tropical soils such as laterite and peat face heavy nutrient leaching under monsoon rains. Co-composting rice-husk biochar with mature compost builds microporous habitats for beneficial microbes while retaining potassium and phosphorus.\n\nField Protocol:\n1. Charge biochar by mixing 1:3 with compost or manure for 7–14 days prior to field application.\n2. Incorporate 2–4 t/ha along planting beds before seeding.\n3. Pair with dolomite lime when pH falls below 5.5.\n\nExpect steadier dry-season soil moisture and significantly higher NPK fertilizer efficiency."
            ),
            category = t("Konservasi Tanah", "Soil Health"),
            readTimeMinutes = 4,
            dateLabel = "2026",
            accentHex = 0xFF1F4E35
        ),
        CampaignArticle(
            id = "precision-iot-irrigation",
            title = t(
                "Irigasi Presisi dengan Sensor Kelembaban FC28 & DHT11",
                "Precision Irrigation with FC28 Moisture & DHT11 Sensors"
            ),
            summary = t(
                "Optimalkan jadwal siram berbasis ambang kelembaban 20–60% dan suhu tanah 11–30°C untuk menghemat air hingga 35%.",
                "Optimize watering schedules using real-time 20–60% soil moisture and 11–30°C thermal thresholds to cut water use by 35%."
            ),
            body = t(
                "Penyiraman berlebihan tidak hanya memboroskan air, tetapi juga memicu busuk akar dan pencucian nitrogen. Dengan modul IoT SoilIt (ESP32 + DHT11 + FC28), petani dapat memantau kelembaban dan suhu tanah secara langsung dari ponsel.\n\nPanduan Ambang Kondisi:\n• Baik (Optimal): Suhu 11–30°C dan Kelembaban 20–60%.\n• Sedang (Waspada): Salah satu parameter keluar dari zona ideal — jadwalkan irigasi ringan atau pemasangan mulsa.\n• Buruk (Kritis): Suhu >30°C dan Kelembaban <20% — segera aktifkan irigasi tetes pada pagi/sore hari.",
                "Over-irrigation wastes water, suffocates roots, and flushes nitrate below the root zone. Using the SoilIt IoT probe (ESP32 + DHT11 + FC28), growers can track real-time root-zone moisture and temperature right inside the app.\n\nThreshold Playbook:\n• Good (Optimal): Temperature 11–30°C and Moisture 20–60%.\n• Average (Watch): One metric outside ideal band—adjust mulching or schedule light irrigation.\n• Bad (Critical): Temperature >30°C with Moisture <20%—trigger drip irrigation immediately at dawn or dusk."
            ),
            category = t("Smart Farming IoT", "Smart Farming IoT"),
            readTimeMinutes = 3,
            dateLabel = "2026",
            accentHex = 0xFF1B6B85
        ),
        CampaignArticle(
            id = "photo-sampling-best-practice",
            title = t(
                "Cara Mengambil Foto Sampel Tanah untuk Akurasi AI Terbaik",
                "How to Capture Soil Photos for Peak AI Accuracy"
            ),
            summary = t(
                "5 teknik sederhana pengambilan sampel tanah agar model MobileNetV2 SoilIt membaca tekstur & warna secara presisi.",
                "5 simple field photography tips so SoilIt's MobileNetV2 vision engine reads soil color and texture with maximum precision."
            ),
            body = t(
                "Klasifikasi citra tanah sangat dipengaruhi oleh pencahayaan dan kebersihan permukaan sampel. Ikuti panduan berikut:\n\n1. Bersihkan serasah daun, batu besar, dan rumput di permukaan tanah.\n2. Ambil sampel kedalaman 5–10 cm (zona olah akar) agar warna asli tanah terlihat.\n3. Hindari bayangan keras atau lampu kilat terlalu dekat—gunakan cahaya alami merata.\n4. Isi seluruh bingkai retikel kamera (jarak 15–25 cm) dengan tekstur tanah.\n5. Gunakan mode Hybrid AI saat ragu agar sistem memverifikasi prediksi berkeyakinan rendah dengan Cloud API.",
                "Vision-based soil classification depends on clean framing and natural illumination. Follow these 5 field tips:\n\n1. Clear surface leaves, grass, and large debris before capturing.\n2. Expose topsoil at 5–10 cm depth so true mineral & organic color is visible.\n3. Avoid harsh shadows or overexposed flash—even natural daylight yields highest accuracy.\n4. Fill the entire targeting reticle (15–25 cm distance) with the soil texture.\n5. Enable Hybrid AI Mode whenever you want low-confidence edge scans automatically double-checked via Cloud API."
            ),
            category = t("Panduan AI", "AI Field Guide"),
            readTimeMinutes = 3,
            dateLabel = "2026",
            accentHex = 0xFF8C5327
        ),
        CampaignArticle(
            id = "peatland-zero-burn",
            title = t(
                "Pertanian Gambut Berkelanjutan Tanpa Bakar (PLTB)",
                "Zero-Burn Sustainable Peatland Cultivation"
            ),
            summary = t(
                "Menjaga muka air gambut dan memanfaatkan komoditas adaptif seperti nanas, cabai, dan paludikultur.",
                "Protecting peat water tables while cultivating profitable acid-tolerant crops like pineapple, chili, and paludiculture."
            ),
            body = t(
                "Lahan gambut menyimpan cadangan karbon masif bagi iklim Indonesia. Pembukaan lahan tanpa bakar dengan pengelolaan tinggi muka air 30–40 cm menjaga produktivitas jangka panjang tanpa memicu kebakaran maupun subsiden tanah.\n\nKomoditas unggulan ramah gambut meliputi nanas, cabai, mentimun, ubi jalar, dan jenis pohon paludikultur seperti jelutung serta meranti rawa.",
                "Indonesian peatlands store vital global carbon reserves. Zero-burn cultivation combined with maintaining water tables at 30–40 cm delivers steady yields while preventing peat fires and subsidence.\n\nTop peat-friendly crops include pineapple, chili, cucumber, sweet potato, and native paludiculture species."
            ),
            category = t("Keberlanjutan", "Sustainability"),
            readTimeMinutes = 4,
            dateLabel = "2026",
            accentHex = 0xFF3E6B48
        )
    )

    val faqs: List<FaqEntry> = listOf(
        FaqEntry(
            id = "faq-1",
            category = t("AI & Model", "AI & Models"),
            question = t(
                "Apakah SoilIt bisa mendeteksi jenis tanah tanpa koneksi internet?",
                "Can SoilIt classify soil types completely offline?"
            ),
            answer = t(
                "Ya! SoilIt membawa model TensorFlow Lite (MobileNetV2) langsung di dalam ponsel sehingga Anda dapat memindai 11 jenis tanah Indonesia, melihat 220+ rekomendasi tanaman, dan menggunakan semua kalkulator agronomi 100% offline di kebun.",
                "Yes! SoilIt bundles an on-device TensorFlow Lite (MobileNetV2) model right on your phone, so you can scan all 11 Indonesian soil types, explore 220+ crops, and run every agronomic calculator 100% offline in the field."
            )
        ),
        FaqEntry(
            id = "faq-2",
            category = t("AI & Model", "AI & Models"),
            question = t(
                "Bagaimana cara memperbarui model AI secara berkala atau memakai API model?",
                "How do periodic OTA model updates and Cloud Inference API work?"
            ),
            answer = t(
                "Buka menu AI Model Hub. Anda dapat memilih mode On-Device TFLite, Hybrid Auto (otomatis cek ke Cloud API jika keyakinan rendah), atau Cloud API penuh. Untuk pembaruan model lokal berkala, aktifkan jadwal Harian/Mingguan (WorkManager) yang mengecek manifest JSON, mengunduh .tflite baru, memverifikasi SHA-256, dan mengaktifkannya otomatis — atau impor file .tflite langsung dari memori HP!",
                "Open the AI Model Hub. You can switch between On-Device TFLite, Hybrid Auto (verifies low-confidence scans with Cloud API), or Cloud API Only. For periodic local updates, enable Daily/Weekly WorkManager sync to pull new .tflite weights from your manifest URL with SHA-256 verification—or import a custom .tflite file straight from device storage!"
            )
        ),
        FaqEntry(
            id = "faq-3",
            category = t("Tanah & Tanaman", "Soil & Crops"),
            question = t(
                "Berapa banyak jenis tanah dan tanaman yang didukung SoilIt?",
                "How many soil classes and crop recommendations are supported?"
            ),
            answer = t(
                "SoilIt mengenali 11 jenis tanah utama Indonesia: Aluvial, Gambut, Humus, Kapur, Laterit, Liat, Litosol, Organosol, Pasir, Regosol, dan Vulkanik — masing-masing dilengkapi profil pH, NPK, drainase, rencana perbaikan tanah 4 langkah, serta 20 rekomendasi tanaman terkurasi (220 entri total).",
                "SoilIt recognizes 11 major Indonesian soil classes—Alluvial, Peat, Humus, Limestone, Laterite, Clay, Lithosol, Organosol, Sandy, Regosol, and Volcanic—each paired with pH, NPK, drainage specs, a 4-step treatment plan, and 20 curated crops (220 total entries)."
            )
        ),
        FaqEntry(
            id = "faq-4",
            category = t("IoT Sensor", "IoT Sensors"),
            question = t(
                "Bagaimana menghubungkan sensor IoT ESP32 (DHT11 & FC28) ke aplikasi?",
                "How do I connect my ESP32 (DHT11 & FC28) IoT sensor to SoilIt?"
            ),
            answer = t(
                "Buka tab IoT Monitor, pilih mode Live HTTP, dan masukkan URL endpoint ESP32/server Anda (misalnya http://192.168.1.50/sensor yang mengembalikan JSON temperature & moisture). Jika belum memiliki perangkat fisik, Anda tetap bisa memakai Simulator Lapangan bawaan untuk latihan dan simulasi irigasi.",
                "Open the IoT Monitor screen, switch to Live HTTP mode, and enter your ESP32 or API endpoint URL returning JSON temperature & moisture fields. Don't have hardware yet? Use the built-in Field Simulator to test drought, optimal, and saturated scenarios."
            )
        ),
        FaqEntry(
            id = "faq-5",
            category = t("Kalkulator & PDF", "Calculators & PDF"),
            question = t(
                "Bisakah hasil analisis tanah diekspor menjadi laporan PDF?",
                "Can I export my soil analysis as a shareable PDF lab report?"
            ),
            answer = t(
                "Ya! Pada halaman Hasil Analisis Tanah atau Riwayat, ketuk 'Ekspor PDF Lab' untuk membuat laporan A4 lengkap berisi foto sampel, grafik probabilitas Top-5 AI, profil ilmiah tanah, pembacaan sensor IoT, rencana perlakuan, dan daftar tanaman rekomendasi yang siap dibagikan ke WhatsApp atau dicetak.",
                "Yes! From any Soil Result or History detail view, tap 'Export PDF Lab Report' to generate a branded A4 report with sample photo, Top-5 AI probability chart, scientific soil profile, IoT telemetry, treatment steps, and recommended crops ready to share or print."
            )
        ),
        FaqEntry(
            id = "faq-6",
            category = t("Kalkulator & PDF", "Calculators & PDF"),
            question = t(
                "Seberapa akurat dosis pupuk NPK dan kapur dolomit dari Kalkulator Agronomi?",
                "How accurate are the NPK fertilizer and dolomite lime calculators?"
            ),
            answer = t(
                "Perhitungan menggunakan koefisien kebutuhan hara tanaman tropis, tingkat kesuburan dasar N-P-K tiap jenis tanah, dan kapasitas penyangga (buffer capacity) pH tanah. Gunakan sebagai panduan dosis awal yang cepat; untuk lahan komersial skala besar tetap kombinasikan dengan uji lab tanah berkala.",
                "Calculations use tropical crop nutrient demand tables adjusted for each soil's native N-P-K baseline and pH buffer capacity. Use them as fast precision baseline targets alongside periodic lab tests for large commercial farms."
            )
        )
    )
}

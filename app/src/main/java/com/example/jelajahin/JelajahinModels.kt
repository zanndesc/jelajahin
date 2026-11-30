package com.example.jelajahin

import java.text.NumberFormat
import java.util.Locale

data class TicketPackage(
    val id: String,
    val title: String,
    val badge: String,
    val subtitle: String,
    val price: Int,
    val remainingQuota: Int,
    val benefits: List<String>,
    var quantity: Int = 0
)

data class RideItem(
    val id: String,
    val name: String,
    val category: String,
    val tagline: String,
    val waitMinutes: Int,
    val minHeightCm: Int,
    val rating: String,
    val fastTrackAvailable: Boolean,
    val accentHex: String,
    var isSelectedForTrip: Boolean = false
)

data class ReservationRecord(
    val code: String,
    val visitDate: String,
    val sessionTime: String,
    val visitorCount: Int,
    val customerName: String,
    val customerEmail: String,
    val customerPhone: String,
    val notes: String,
    val ticketSummary: String,
    val selectedRides: List<String>,
    val totalAmount: Int,
    var status: String // "Menunggu Verifikasi Admin" atau "Diterima & Aktif"
)

data class ActivityLogItem(
    val time: String,
    val rideName: String,
    val note: String
)

object JelajahinRepository {
    var currentUserName: String = "Nanai"
    var currentUserEmail: String = "nanai@gmail.com"
    var isGuestMode: Boolean = false
    var isCheckedIn: Boolean = false
    var checkInTime: String = "-"

    val ticketPackages = mutableListOf(
        TicketPackage(
            id = "TKT-EXP",
            title = "Paket Bundling Dufan Express + Wahana",
            badge = "BEST VALUE • HEMAT 35%",
            subtitle = "Akses prioritas bebas antre di wahana favorit sepanjang hari",
            price = 425000,
            remainingQuota = 120,
            benefits = listOf(
                "Tiket Masuk Gerbang Utama Dufan",
                "Akses Fast Track 5 Wahana Bebas Antre",
                "1 Voucher Makan Resto Dufan"
            ),
            quantity = 1
        ),
        TicketPackage(
            id = "TKT-REG",
            title = "Tiket Masuk Reguler Dufan",
            badge = "POPULER",
            subtitle = "Pilihan fleksibel menikmati wahana di seluruh kawasan",
            price = 250000,
            remainingQuota = 850,
            benefits = listOf(
                "Tiket Masuk Standar Semua Kawasan Dunia Fantasi",
                "Berlaku untuk kunjungan 1 hari penuh"
            ),
            quantity = 0
        ),
        TicketPackage(
            id = "TKT-GRP",
            title = "Paket Rombongan & Komunitas",
            badge = "MIN. 10 ORANG",
            subtitle = "Khusus rombongan sekolah, korporat, atau komunitas",
            price = 210000,
            remainingQuota = 300,
            benefits = listOf(
                "Tiket Masuk Rombongan Terpadu",
                "Pendamping Pemandu Area Taman Hiburan"
            ),
            quantity = 0
        )
    )

    val rides = mutableListOf(
        RideItem(
            id = "R1",
            name = "Halilintar",
            category = "Ekstrem",
            tagline = "Roller coaster berkecepatan tinggi dengan loop terbalik 360°",
            waitMinutes = 15,
            minHeightCm = 125,
            rating = "4.9",
            fastTrackAvailable = true,
            accentHex = "#DC2626",
            isSelectedForTrip = true
        ),
        RideItem(
            id = "R2",
            name = "Tornado",
            category = "Ekstrem",
            tagline = "Wahana sensasi putaran 360 derajat di udara dengan ketinggian ekstrem",
            waitMinutes = 20,
            minHeightCm = 130,
            rating = "4.8",
            fastTrackAvailable = true,
            accentHex = "#EA580C",
            isSelectedForTrip = true
        ),
        RideItem(
            id = "R3",
            name = "Arung Jeram",
            category = "Air",
            tagline = "Petualangan arung jeram basah menyusuri sungai buatan berarus deras",
            waitMinutes = 10,
            minHeightCm = 110,
            rating = "4.9",
            fastTrackAvailable = true,
            accentHex = "#0284C7",
            isSelectedForTrip = true
        ),
        RideItem(
            id = "R4",
            name = "Hysteria",
            category = "Ekstrem",
            tagline = "Ditembakkan ke atas 60 meter dalam hitungan detik dengan akselerasi 4G",
            waitMinutes = 10,
            minHeightCm = 140,
            rating = "4.8",
            fastTrackAvailable = true,
            accentHex = "#7C3AED"
        ),
        RideItem(
            id = "R5",
            name = "Bianglala",
            category = "Keluarga",
            tagline = "Kincir raksasa setinggi 30 meter dengan pemandangan pesisir Ancol",
            waitMinutes = 5,
            minHeightCm = 0,
            rating = "4.7",
            fastTrackAvailable = false,
            accentHex = "#059669"
        ),
        RideItem(
            id = "R6",
            name = "Kereta Misteri",
            category = "Indoor",
            tagline = "Indoor coaster bertema misteri gelap penuh efek visual dan kejutan",
            waitMinutes = 25,
            minHeightCm = 125,
            rating = "4.9",
            fastTrackAvailable = true,
            accentHex = "#334155"
        ),
        RideItem(
            id = "R7",
            name = "Istana Boneka",
            category = "Keluarga",
            tagline = "Perjalanan perahu santai mengelilingi budaya nusantara & dunia",
            waitMinutes = 5,
            minHeightCm = 0,
            rating = "4.8",
            fastTrackAvailable = false,
            accentHex = "#DB2777"
        )
    )

    val reservations = mutableListOf(
        ReservationRecord(
            code = "#DFN-2026-081",
            visitDate = "Sabtu, 25 Mei 2026",
            sessionTime = "10:00 - 18:00 WIB",
            visitorCount = 2,
            customerName = "Findy Alamsyah",
            customerEmail = "findy.wisata@gmail.com",
            customerPhone = "+62 812-3456-7890",
            notes = "Mohon sediakan bantuan akses kursi roda untuk 1 orang lansia di gerbang Dufan.",
            ticketSummary = "2x Paket Bundling Dufan Express + Fast Track",
            selectedRides = listOf("Halilintar", "Tornado", "Arung Jeram"),
            totalAmount = 850000,
            status = "Menunggu Verifikasi Admin"
        )
    )

    val activityLogs = mutableListOf(
        ActivityLogItem(
            time = "10:35 WIB",
            rideName = "Halilintar",
            note = "Menggunakan jalur Fast Track, antrean cuma 5 menit!"
        ),
        ActivityLogItem(
            time = "11:20 WIB",
            rideName = "Arung Jeram",
            note = "Seru banget bareng rombongan, wajib bawa baju ganti."
        )
    )

    fun formatRupiah(amount: Int): String {
        val formatter = NumberFormat.getNumberInstance(Locale("in", "ID"))
        return "Rp ${formatter.format(amount)}"
    }
}
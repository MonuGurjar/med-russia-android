package com.medrussia.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.medrussia.app.data.model.UniversityDto
import com.medrussia.app.data.repository.UniversityRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

val ALL_40_UNIVERSITIES: List<UniversityDto> = listOf(
    UniversityDto(
        id = "bashkir",
        name = "Bashkir State Medical University",
        city = "Ufa, Russia",
        annualTuitionRub = 340000,
        annualHostelRub = 40000,
        ranking = "#1 Popular for Indians",
        imageUrl = "https://images.unsplash.com/photo-1541339907198-e08756dedf3f?auto=format&fit=crop&w=600&q=80",
        isNmcRecognized = true,
        hasIndianMess = true,
        establishedYear = 1932,
        courseDurationYears = 6.0,
        description = "Renowned for extensive Indian student community, direct clinical exposure, and experienced English-medium faculty."
    ),
    UniversityDto(
        id = "kazan",
        name = "Kazan Federal University",
        city = "Kazan, Russia",
        annualTuitionRub = 460000,
        annualHostelRub = 50000,
        ranking = "Top 10 Russia",
        imageUrl = "https://images.unsplash.com/photo-1562774053-701939374585?auto=format&fit=crop&w=600&q=80",
        isNmcRecognized = true,
        hasIndianMess = true,
        establishedYear = 1804,
        courseDurationYears = 6.0,
        description = "One of Russia's oldest top-tier federal universities located in the vibrant, safe cultural hub of Kazan."
    ),
    UniversityDto(
        id = "sechenov",
        name = "Sechenov First Moscow State Medical University",
        city = "Moscow, Russia",
        annualTuitionRub = 780000,
        annualHostelRub = 90000,
        ranking = "Premier Institute",
        imageUrl = "https://images.unsplash.com/photo-1576091160399-112ba8d25d1d?auto=format&fit=crop&w=600&q=80",
        isNmcRecognized = true,
        hasIndianMess = true,
        establishedYear = 1758,
        courseDurationYears = 6.0,
        description = "The flagship medical institute of Russia located in central Moscow, offering unmatched clinical hospital rotations."
    ),
    UniversityDto(
        id = "orel",
        name = "Orel State Medical University",
        city = "Orel, Russia",
        annualTuitionRub = 280000,
        annualHostelRub = 30000,
        ranking = "Best Budget",
        imageUrl = "https://images.unsplash.com/photo-1582719508461-905c673771fd?auto=format&fit=crop&w=600&q=80",
        isNmcRecognized = true,
        hasIndianMess = true,
        establishedYear = 1931,
        courseDurationYears = 6.0,
        description = "Highly economical tuition fee structure with strong practical training and comfortable hostel accommodation."
    ),
    UniversityDto(
        id = "kursk",
        name = "Kursk State Medical University",
        city = "Kursk, Russia",
        annualTuitionRub = 390000,
        annualHostelRub = 45000,
        ranking = "English Pioneer",
        imageUrl = "https://images.unsplash.com/photo-1519452635265-7b1fbfd1e4e0?auto=format&fit=crop&w=600&q=80",
        isNmcRecognized = true,
        hasIndianMess = true,
        establishedYear = 1935,
        courseDurationYears = 6.0,
        description = "First university in Russia to offer complete English-medium MBBS courses, with thousands of successful Indian alumni."
    ),
    UniversityDto(
        id = "samara",
        name = "Samara State Medical University",
        city = "Samara, Russia",
        annualTuitionRub = 350000,
        annualHostelRub = 38000,
        ranking = "Clinical Pioneer",
        imageUrl = "https://images.unsplash.com/photo-1516549655169-df83a0774514?auto=format&fit=crop&w=600&q=80",
        isNmcRecognized = true,
        hasIndianMess = true,
        establishedYear = 1919,
        courseDurationYears = 6.0,
        description = "Home to advanced 3D virtual anatomical dissection tables and cutting-edge biomedical research centers."
    ),
    UniversityDto(
        id = "pirogov",
        name = "Pirogov Russian National Research Medical University",
        city = "Moscow, Russia",
        annualTuitionRub = 650000,
        annualHostelRub = 80000,
        ranking = "Top Research Hub",
        imageUrl = "https://images.unsplash.com/photo-1584515979956-d9f6e5d09982?auto=format&fit=crop&w=600&q=80",
        isNmcRecognized = true,
        hasIndianMess = true,
        establishedYear = 1906,
        courseDurationYears = 6.0,
        description = "One of the largest medical universities in Europe, located in Moscow with extensive clinical hospital network."
    ),
    UniversityDto(
        id = "pavlov",
        name = "Pavlov First Saint Petersburg State Medical University",
        city = "Saint Petersburg, Russia",
        annualTuitionRub = 590000,
        annualHostelRub = 75000,
        ranking = "St. Petersburg Flagship",
        imageUrl = "https://images.unsplash.com/photo-1517486808906-6ca8b3f04846?auto=format&fit=crop&w=600&q=80",
        isNmcRecognized = true,
        hasIndianMess = true,
        establishedYear = 1897,
        courseDurationYears = 6.0,
        description = "Historic medical institution in Saint Petersburg with world-class faculty and specialized surgical departments."
    ),
    UniversityDto(
        id = "kazan_state",
        name = "Kazan State Medical University",
        city = "Kazan, Russia",
        annualTuitionRub = 430000,
        annualHostelRub = 45000,
        ranking = "Top Medical School",
        imageUrl = "https://images.unsplash.com/photo-1523240795612-9a054b0db644?auto=format&fit=crop&w=600&q=80",
        isNmcRecognized = true,
        hasIndianMess = true,
        establishedYear = 1814,
        courseDurationYears = 6.0,
        description = "Over 200 years of clinical excellence, highly popular among international students with dedicated Indian mess."
    ),
    UniversityDto(
        id = "crimea",
        name = "Crimea Federal University (Medical Academy)",
        city = "Simferopol, Crimea",
        annualTuitionRub = 320000,
        annualHostelRub = 35000,
        ranking = "High FMGE Pass",
        imageUrl = "https://images.unsplash.com/photo-1523050854058-8df90110c9f1?auto=format&fit=crop&w=600&q=80",
        isNmcRecognized = true,
        hasIndianMess = true,
        establishedYear = 1931,
        courseDurationYears = 6.0,
        description = "Sub-tropical pleasant climate, extensive clinical training, and historically one of the highest FMGE passing percentages."
    ),
    UniversityDto(
        id = "altai",
        name = "Altai State Medical University",
        city = "Barnaul, Russia",
        annualTuitionRub = 290000,
        annualHostelRub = 30000,
        ranking = "Best Value",
        imageUrl = "https://images.unsplash.com/photo-1546410531-bb4caa6b424d?auto=format&fit=crop&w=600&q=80",
        isNmcRecognized = true,
        hasIndianMess = true,
        establishedYear = 1954,
        courseDurationYears = 6.0,
        description = "Affordable fee structure, modern simulation centers, and a large thriving Indian student community."
    ),
    UniversityDto(
        id = "volgograd",
        name = "Volgograd State Medical University",
        city = "Volgograd, Russia",
        annualTuitionRub = 360000,
        annualHostelRub = 40000,
        ranking = "Top Indian Hub",
        imageUrl = "https://images.unsplash.com/photo-1571260899304-425eee4c7efc?auto=format&fit=crop&w=600&q=80",
        isNmcRecognized = true,
        hasIndianMess = true,
        establishedYear = 1935,
        courseDurationYears = 6.0,
        description = "Decades of experience in training Indian doctors with recognized teaching hospitals across Volgograd."
    ),
    UniversityDto(
        id = "orenburg",
        name = "Orenburg State Medical University",
        city = "Orenburg, Russia",
        annualTuitionRub = 310000,
        annualHostelRub = 35000,
        ranking = "Practical Focus",
        imageUrl = "https://images.unsplash.com/photo-1564981797816-1043664bf78d?auto=format&fit=crop&w=600&q=80",
        isNmcRecognized = true,
        hasIndianMess = true,
        establishedYear = 1944,
        courseDurationYears = 6.0,
        description = "High standard of practical medical education with 8 associated clinical hospitals and modern hostel facilities."
    ),
    UniversityDto(
        id = "smolensk",
        name = "Smolensk State Medical University",
        city = "Smolensk, Russia",
        annualTuitionRub = 370000,
        annualHostelRub = 42000,
        ranking = "Western Russia Hub",
        imageUrl = "https://images.unsplash.com/photo-1524178232363-1fb2b075b655?auto=format&fit=crop&w=600&q=80",
        isNmcRecognized = true,
        hasIndianMess = true,
        establishedYear = 1920,
        courseDurationYears = 6.0,
        description = "Strategically located between Moscow and Western Europe, offering high faculty-to-student ratios."
    ),
    UniversityDto(
        id = "tver",
        name = "Tver State Medical University",
        city = "Tver, Russia",
        annualTuitionRub = 380000,
        annualHostelRub = 45000,
        ranking = "Near Moscow",
        imageUrl = "https://images.unsplash.com/photo-1509062522246-3755977927d7?auto=format&fit=crop&w=600&q=80",
        isNmcRecognized = true,
        hasIndianMess = true,
        establishedYear = 1936,
        courseDurationYears = 6.0,
        description = "Located only 160 km from Moscow, featuring excellent English-medium professors and Indian dining."
    ),
    UniversityDto(
        id = "mechnikov",
        name = "North-Western State Medical University (Mechnikov)",
        city = "Saint Petersburg, Russia",
        annualTuitionRub = 550000,
        annualHostelRub = 70000,
        ranking = "Top Research St. Pete",
        imageUrl = "https://images.unsplash.com/photo-1513542789411-b6a5d4f31634?auto=format&fit=crop&w=600&q=80",
        isNmcRecognized = true,
        hasIndianMess = true,
        establishedYear = 1907,
        courseDurationYears = 6.0,
        description = "Premier research and clinical medical academy in Saint Petersburg named after Nobel Laureate I.I. Mechnikov."
    ),
    UniversityDto(
        id = "fefu",
        name = "Far Eastern Federal University (Biomedicine)",
        city = "Vladivostok, Russia",
        annualTuitionRub = 420000,
        annualHostelRub = 50000,
        ranking = "Ultra-Modern Campus",
        imageUrl = "https://images.unsplash.com/photo-1541829070764-84a7d30dd3f3?auto=format&fit=crop&w=600&q=80",
        isNmcRecognized = true,
        hasIndianMess = true,
        establishedYear = 1899,
        courseDurationYears = 6.0,
        description = "World-class island campus with robotic surgery training suites and ultra-modern medical centers."
    ),
    UniversityDto(
        id = "ural",
        name = "Ural State Medical University",
        city = "Yekaterinburg, Russia",
        annualTuitionRub = 375000,
        annualHostelRub = 40000,
        ranking = "Ural Leader",
        imageUrl = "https://images.unsplash.com/photo-1498243691581-b145c3f54a5a?auto=format&fit=crop&w=600&q=80",
        isNmcRecognized = true,
        hasIndianMess = true,
        establishedYear = 1930,
        courseDurationYears = 6.0,
        description = "The premier medical institute in the Ural region located in Russia's fourth-largest metropolitan city."
    ),
    UniversityDto(
        id = "siberian",
        name = "Siberian State Medical University",
        city = "Tomsk, Russia",
        annualTuitionRub = 360000,
        annualHostelRub = 38000,
        ranking = "Top 3 Medical Russia",
        imageUrl = "https://images.unsplash.com/photo-1522202176988-66273c2fd55f?auto=format&fit=crop&w=600&q=80",
        isNmcRecognized = true,
        hasIndianMess = true,
        establishedYear = 1888,
        courseDurationYears = 6.0,
        description = "Consistently ranked among the top 3 specialized medical universities in the entire Russian Federation."
    ),
    UniversityDto(
        id = "yaroslavl",
        name = "Yaroslavl State Medical University",
        city = "Yaroslavl, Russia",
        annualTuitionRub = 340000,
        annualHostelRub = 36000,
        ranking = "Golden Ring Hub",
        imageUrl = "https://images.unsplash.com/photo-1517245386807-bb43f82c33c4?auto=format&fit=crop&w=600&q=80",
        isNmcRecognized = true,
        hasIndianMess = true,
        establishedYear = 1944,
        courseDurationYears = 6.0,
        description = "Located in the UNESCO World Heritage city of Yaroslavl, offering peaceful student life and strong clinical mentors."
    ),
    UniversityDto(
        id = "ryazan",
        name = "Ryazan State Medical University",
        city = "Ryazan, Russia",
        annualTuitionRub = 365000,
        annualHostelRub = 40000,
        ranking = "Pavlov Legacy",
        imageUrl = "https://images.unsplash.com/photo-1531482615713-2afd69097998?auto=format&fit=crop&w=600&q=80",
        isNmcRecognized = true,
        hasIndianMess = true,
        establishedYear = 1943,
        courseDurationYears = 6.0,
        description = "Named after Academician I.P. Pavlov, known for strong international student support and proximity to Moscow."
    ),
    UniversityDto(
        id = "ivanovo",
        name = "Ivanovo State Medical Academy",
        city = "Ivanovo, Russia",
        annualTuitionRub = 315000,
        annualHostelRub = 32000,
        ranking = "Safe Student City",
        imageUrl = "https://images.unsplash.com/photo-1427504494785-3a9ca7044f45?auto=format&fit=crop&w=600&q=80",
        isNmcRecognized = true,
        hasIndianMess = true,
        establishedYear = 1930,
        courseDurationYears = 6.0,
        description = "Cozy, student-friendly city with affordable living costs and high clinical patient exposure."
    ),
    UniversityDto(
        id = "saratov",
        name = "Saratov State Medical University",
        city = "Saratov, Russia",
        annualTuitionRub = 350000,
        annualHostelRub = 38000,
        ranking = "Volga Medical Leader",
        imageUrl = "https://images.unsplash.com/photo-1513258496099-48168024aec0?auto=format&fit=crop&w=600&q=80",
        isNmcRecognized = true,
        hasIndianMess = true,
        establishedYear = 1909,
        courseDurationYears = 6.0,
        description = "One of the oldest universities on the Volga river with massive university-owned hospital complexes."
    ),
    UniversityDto(
        id = "voronezh",
        name = "Voronezh State Medical University",
        city = "Voronezh, Russia",
        annualTuitionRub = 370000,
        annualHostelRub = 40000,
        ranking = "Central Russia Hub",
        imageUrl = "https://images.unsplash.com/photo-1581056771107-24ca5f033842?auto=format&fit=crop&w=600&q=80",
        isNmcRecognized = true,
        hasIndianMess = true,
        establishedYear = 1918,
        courseDurationYears = 6.0,
        description = "Named after N.N. Burdenko, offering comprehensive medical training and state-of-the-art diagnostic labs."
    ),
    UniversityDto(
        id = "rostov",
        name = "Rostov State Medical University",
        city = "Rostov-on-Don, Russia",
        annualTuitionRub = 380000,
        annualHostelRub = 45000,
        ranking = "Southern Capital Hub",
        imageUrl = "https://images.unsplash.com/photo-1516321318423-f06f85e504b3?auto=format&fit=crop&w=600&q=80",
        isNmcRecognized = true,
        hasIndianMess = true,
        establishedYear = 1915,
        courseDurationYears = 6.0,
        description = "The largest medical education center in Southern Russia with warm weather and excellent campus hostels."
    ),
    UniversityDto(
        id = "kemerovo",
        name = "Kemerovo State Medical University",
        city = "Kemerovo, Russia",
        annualTuitionRub = 295000,
        annualHostelRub = 30000,
        ranking = "Affordable Siberia",
        imageUrl = "https://images.unsplash.com/photo-1507679799987-c73779587ccf?auto=format&fit=crop&w=600&q=80",
        isNmcRecognized = true,
        hasIndianMess = true,
        establishedYear = 1956,
        courseDurationYears = 6.0,
        description = "High quality medical training at very reasonable tuition costs, welcoming international students for decades."
    ),
    UniversityDto(
        id = "novosibirsk",
        name = "Novosibirsk State Medical University",
        city = "Novosibirsk, Russia",
        annualTuitionRub = 410000,
        annualHostelRub = 48000,
        ranking = "Scientific Capital",
        imageUrl = "https://images.unsplash.com/photo-1532094349884-543bc11b234d?auto=format&fit=crop&w=600&q=80",
        isNmcRecognized = true,
        hasIndianMess = true,
        establishedYear = 1935,
        courseDurationYears = 6.0,
        description = "Located in Russia's premier science hub of Novosibirsk, with heavy emphasis on cutting-edge clinical research."
    ),
    UniversityDto(
        id = "astrakhan",
        name = "Astrakhan State Medical University",
        city = "Astrakhan, Russia",
        annualTuitionRub = 330000,
        annualHostelRub = 35000,
        ranking = "Warm Climate",
        imageUrl = "https://images.unsplash.com/photo-1527689368864-3a821dbccc34?auto=format&fit=crop&w=600&q=80",
        isNmcRecognized = true,
        hasIndianMess = true,
        establishedYear = 1918,
        courseDurationYears = 6.0,
        description = "Located on the Caspian Sea coast, offering warm weather, dedicated Indian mess, and century-old medical heritage."
    ),
    UniversityDto(
        id = "chuvash",
        name = "Chuvash State University (Medical Faculty)",
        city = "Cheboksary, Russia",
        annualTuitionRub = 275000,
        annualHostelRub = 28000,
        ranking = "Super Budget",
        imageUrl = "https://images.unsplash.com/photo-1517486808906-6ca8b3f04846?auto=format&fit=crop&w=600&q=80",
        isNmcRecognized = true,
        hasIndianMess = true,
        establishedYear = 1967,
        courseDurationYears = 6.0,
        description = "One of the cleanest and safest cities in Russia, featuring low living costs and recognized medical faculty."
    ),
    UniversityDto(
        id = "dagestan",
        name = "Dagestan State Medical University",
        city = "Makhachkala, Russia",
        annualTuitionRub = 260000,
        annualHostelRub = 25000,
        ranking = "Lowest Budget",
        imageUrl = "https://images.unsplash.com/photo-1541339907198-e08756dedf3f?auto=format&fit=crop&w=600&q=80",
        isNmcRecognized = true,
        hasIndianMess = true,
        establishedYear = 1932,
        courseDurationYears = 6.0,
        description = "Most cost-effective government medical university in Russia with strong surgical and clinical training."
    ),
    UniversityDto(
        id = "izhevsk",
        name = "Izhevsk State Medical Academy",
        city = "Izhevsk, Russia",
        annualTuitionRub = 325000,
        annualHostelRub = 34000,
        ranking = "Indian Favorite",
        imageUrl = "https://images.unsplash.com/photo-1523240795612-9a054b0db644?auto=format&fit=crop&w=600&q=80",
        isNmcRecognized = true,
        hasIndianMess = true,
        establishedYear = 1933,
        courseDurationYears = 6.0,
        description = "Over 1000+ Indian students, Indian food mess on campus, and experienced professors delivering English-medium MBBS."
    ),
    UniversityDto(
        id = "kuban",
        name = "Kuban State Medical University",
        city = "Krasnodar, Russia",
        annualTuitionRub = 390000,
        annualHostelRub = 45000,
        ranking = "Warmest South",
        imageUrl = "https://images.unsplash.com/photo-1562774053-701939374585?auto=format&fit=crop&w=600&q=80",
        isNmcRecognized = true,
        hasIndianMess = true,
        establishedYear = 1920,
        courseDurationYears = 6.0,
        description = "Located in sunny Krasnodar near the Black Sea, known for warm winters and premier surgical facilities."
    ),
    UniversityDto(
        id = "northern",
        name = "Northern State Medical University",
        city = "Arkhangelsk, Russia",
        annualTuitionRub = 345000,
        annualHostelRub = 38000,
        ranking = "Heritage Campus",
        imageUrl = "https://images.unsplash.com/photo-1519452635265-7b1fbfd1e4e0?auto=format&fit=crop&w=600&q=80",
        isNmcRecognized = true,
        hasIndianMess = true,
        establishedYear = 1932,
        courseDurationYears = 6.0,
        description = "One of the first universities in Russia to train international students in English, highly reputable alumni network."
    ),
    UniversityDto(
        id = "pacific",
        name = "Pacific State Medical University",
        city = "Vladivostok, Russia",
        annualTuitionRub = 380000,
        annualHostelRub = 40000,
        ranking = "Maritime Hub",
        imageUrl = "https://images.unsplash.com/photo-1516549655169-df83a0774514?auto=format&fit=crop&w=600&q=80",
        isNmcRecognized = true,
        hasIndianMess = true,
        establishedYear = 1958,
        courseDurationYears = 6.0,
        description = "Leading medical training center of the Russian Pacific coast with specialized hyperbaric and clinical centers."
    ),
    UniversityDto(
        id = "perm",
        name = "Perm State Medical University",
        city = "Perm, Russia",
        annualTuitionRub = 370000,
        annualHostelRub = 42000,
        ranking = "Academic Leader",
        imageUrl = "https://images.unsplash.com/photo-1582719508461-905c673771fd?auto=format&fit=crop&w=600&q=80",
        isNmcRecognized = true,
        hasIndianMess = true,
        establishedYear = 1916,
        courseDurationYears = 6.0,
        description = "Renowned for clinical diagnostics, holding numerous patents and active student exchange programs."
    ),
    UniversityDto(
        id = "pskov",
        name = "Pskov State University (Medical Faculty)",
        city = "Pskov, Russia",
        annualTuitionRub = 290000,
        annualHostelRub = 30000,
        ranking = "EU Border Modern",
        imageUrl = "https://images.unsplash.com/photo-1576091160399-112ba8d25d1d?auto=format&fit=crop&w=600&q=80",
        isNmcRecognized = true,
        hasIndianMess = true,
        establishedYear = 2011,
        courseDurationYears = 6.0,
        description = "Located near the European border, featuring brand-new simulation clinics, smart classrooms, and Indian dining."
    ),
    UniversityDto(
        id = "tula",
        name = "Tula State University (Medical Institute)",
        city = "Tula, Russia",
        annualTuitionRub = 335000,
        annualHostelRub = 35000,
        ranking = "2 Hrs from Moscow",
        imageUrl = "https://images.unsplash.com/photo-1546410531-bb4caa6b424d?auto=format&fit=crop&w=600&q=80",
        isNmcRecognized = true,
        hasIndianMess = true,
        establishedYear = 1930,
        courseDurationYears = 6.0,
        description = "Just 2 hours direct train from Moscow, providing convenient travel and well-equipped clinical teaching hospitals."
    ),
    UniversityDto(
        id = "tyumen",
        name = "Tyumen State Medical University",
        city = "Tyumen, Russia",
        annualTuitionRub = 360000,
        annualHostelRub = 38000,
        ranking = "High-Tech Center",
        imageUrl = "https://images.unsplash.com/photo-1571260899304-425eee4c7efc?auto=format&fit=crop&w=600&q=80",
        isNmcRecognized = true,
        hasIndianMess = true,
        establishedYear = 1963,
        courseDurationYears = 6.0,
        description = "Ultra-modern robotic and surgical simulation hospital units in one of Russia's most prosperous cities."
    ),
    UniversityDto(
        id = "ulyanovsk",
        name = "Ulyanovsk State University (Medical Faculty)",
        city = "Ulyanovsk, Russia",
        annualTuitionRub = 310000,
        annualHostelRub = 32000,
        ranking = "Volga Research Hub",
        imageUrl = "https://images.unsplash.com/photo-1564981797816-1043664bf78d?auto=format&fit=crop&w=600&q=80",
        isNmcRecognized = true,
        hasIndianMess = true,
        establishedYear = 1988,
        courseDurationYears = 6.0,
        description = "Large government campus with English-medium curriculum, comfortable student dormitories, and Indian food options."
    ),
    UniversityDto(
        id = "mordovia",
        name = "Mordovia State University (Medical Faculty)",
        city = "Saransk, Russia",
        annualTuitionRub = 295000,
        annualHostelRub = 30000,
        ranking = "FIFA Infrastructure",
        imageUrl = "https://images.unsplash.com/photo-1524178232363-1fb2b075b655?auto=format&fit=crop&w=600&q=80",
        isNmcRecognized = true,
        hasIndianMess = true,
        establishedYear = 1957,
        courseDurationYears = 6.0,
        description = "Benefited from modern FIFA World Cup infrastructure, clean student hostels, and affordable tuition fees."
    )
)

sealed class UniversityUiState {
    object Loading : UniversityUiState()
    data class Success(val universities: List<UniversityDto>) : UniversityUiState()
    data class Error(val message: String) : UniversityUiState()
}

class UniversityViewModel(
    private val repository: UniversityRepository = UniversityRepository()
) : ViewModel() {

    private var allUniversities: List<UniversityDto> = emptyList()

    private val _uiState = MutableStateFlow<UniversityUiState>(UniversityUiState.Loading)
    val uiState: StateFlow<UniversityUiState> = _uiState.asStateFlow()

    // Filter & Search State
    val searchQuery = MutableStateFlow("")
    val selectedFilter = MutableStateFlow("All") // "All", "NMC Recognized", "Indian Mess", "Budget (< ₹3.5L)", "Top Ranked"
    val selectedSort = MutableStateFlow("Popularity") // "Popularity", "Fee: Low to High", "Fee: High to Low"

    // Compare Selection (Max 4 universities)
    val selectedForCompare = MutableStateFlow<Set<String>>(emptySet())

    init {
        fetchUniversities()
    }

    fun fetchUniversities() {
        _uiState.value = UniversityUiState.Loading
        viewModelScope.launch {
            val result = repository.getUniversities()
            result.fold(
                onSuccess = { list ->
                    allUniversities = list
                    applyFilters()
                },
                onFailure = { error ->
                    _uiState.value = UniversityUiState.Error(error.message ?: "Failed to fetch universities from platform")
                }
            )
        }
    }

    fun onSearchQueryChanged(query: String) {
        searchQuery.value = query
        applyFilters()
    }

    fun onFilterSelected(filter: String) {
        selectedFilter.value = filter
        applyFilters()
    }

    fun onSortSelected(sort: String) {
        selectedSort.value = sort
        applyFilters()
    }

    fun toggleCompare(universityId: String) {
        val current = selectedForCompare.value.toMutableSet()
        if (current.contains(universityId)) {
            current.remove(universityId)
        } else {
            if (current.size < 4) {
                current.add(universityId)
            }
        }
        selectedForCompare.value = current
    }

    fun clearCompare() {
        selectedForCompare.value = emptySet()
    }

    private fun applyFilters() {
        var filtered = allUniversities

        // Search query filter
        val query = searchQuery.value.trim().lowercase()
        if (query.isNotEmpty()) {
            filtered = filtered.filter {
                it.name.lowercase().contains(query) || it.city.lowercase().contains(query)
            }
        }

        // Chip category filter
        when (selectedFilter.value) {
            "NMC Recognized" -> filtered = filtered.filter { it.isNmcRecognized }
            "Indian Mess" -> filtered = filtered.filter { it.hasIndianMess }
            "Budget (< ₹3.5L)" -> filtered = filtered.filter { it.annualTuitionRub <= 350000 }
            "Top Ranked" -> filtered = filtered.filter { it.ranking?.contains("Top") == true || it.ranking?.contains("#1") == true || it.ranking?.contains("Premier") == true }
        }

        // Sorting
        filtered = when (selectedSort.value) {
            "Fee: Low to High" -> filtered.sortedBy { it.annualTuitionRub }
            "Fee: High to Low" -> filtered.sortedByDescending { it.annualTuitionRub }
            else -> filtered // Default popularity
        }

        _uiState.value = UniversityUiState.Success(filtered)
    }

    suspend fun getUniversityDetails(id: String): Result<UniversityDto> {
        val result = repository.getUniversityById(id)
        if (result.isSuccess) {
            val detailDto = result.getOrThrow()
            allUniversities = allUniversities.map {
                if (it.id.equals(id, ignoreCase = true) || it.code?.equals(id, ignoreCase = true) == true) detailDto else it
            }
        }
        return result
    }

    fun getUniversityById(id: String): UniversityDto? {
        return allUniversities.find { it.id.equals(id, ignoreCase = true) || it.code?.equals(id, ignoreCase = true) == true }
    }
}

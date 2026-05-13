package com.example.shilpakalashowcase.data

import java.net.URLEncoder

object HeritageSeedFactory {
    private data class Site(
        val name: String,
        val state: String,
        val district: String,
        val style: String,
        val dynasty: String,
        val lat: Double,
        val lng: Double,
        val wikiTitle: String,
        val category: String,
        val period: String,
        val description: String
    )

    private data class Focus(
        val suffix: String,
        val category: String,
        val description: String
    )

    fun create(): List<HeritageEntry> {
        val baseEntries = sites.mapIndexed { index, site ->
            site.toEntry(index = index, focus = null)
        }
        val focusEntries = sites
            .filterIndexed { index, _ -> index % 2 == 0 || index % 5 == 0 }
            .mapIndexed { index, site ->
                site.toEntry(index = index + 1000, focus = focusFor(site))
            }

        return (baseEntries + focusEntries)
            .distinctBy { it.id }
            .take(132)
    }

    private fun Site.toEntry(index: Int, focus: Focus?): HeritageEntry {
        val title = if (focus == null) name else "$name ${focus.suffix}"
        val categoryValue = focus?.category ?: category
        val shortText = focus?.description ?: description
        val longText = buildString {
            append(shortText)
            append(" ")
            append(name)
            append(" is part of the Shilpa-Kala heritage catalogue for ")
            append(state)
            append(", connecting temple geography, dynasty patronage, stone craft, sculpture programs and living pilgrimage memory. ")
            append("The entry is curated for museum-style exploration with district, period, coordinates and architectural style, then enriched with live Wikimedia content when network access is available.")
        }
        val source = "https://en.wikipedia.org/wiki/${wikiTitle.toWikiPath()}"
        val imageSeed = title.toSlug()

        return HeritageEntry(
            id = "${index}_${title.toSlug()}",
            title = title,
            subtitle = "$style | $period",
            shortDescription = shortText,
            longDescription = longText,
            state = state,
            district = district,
            architecturalStyle = style,
            dynasty = dynasty,
            latitude = lat,
            longitude = lng,
            locationInfo = "$name, $district district, $state",
            category = categoryValue,
            period = period,
            significance = significanceFor(this, categoryValue),
            wikiTitle = wikiTitle,
            imageUrl = "https://picsum.photos/seed/shilpakala-$imageSeed/1200/900",
            sourceUrl = source
        )
    }

    private fun focusFor(site: Site): Focus {
        val lowered = "${site.style} ${site.category} ${site.dynasty}".lowercase()
        return when {
            "hoysala" in lowered -> Focus(
                "Sculpture Friezes",
                "Stone carvings",
                "A close study of Hoysala friezes, lathe-turned pillars, deity niches and miniature narrative bands carved with jewel-like precision."
            )
            "vijayanagara" in lowered -> Focus(
                "Mandapa and Royal Axis",
                "Vijayanagara architecture",
                "A cinematic view into Vijayanagara mandapas, market streets, royal enclosures and granite sculpture aligned with ritual movement."
            )
            "chola" in lowered -> Focus(
                "Iconography and Bronze Tradition",
                "South Indian bronze sculptures",
                "A focused entry on Chola sacred proportion, granite temple massing, bronze icon ideals and ritual art traditions."
            )
            "kakatiya" in lowered -> Focus(
                "Carved Pillars and Star Plans",
                "Kakatiya architecture",
                "A study of Kakatiya bracket figures, polished pillars, sandbox foundations and richly carved temple surfaces."
            )
            "cave" in lowered -> Focus(
                "Rock Cut Sculpture Gallery",
                "Cave temples",
                "A rock-cut sculpture entry centered on excavated shrines, relief panels, cave facades and ancient stone engineering."
            )
            "wood" in lowered || "kerala" in lowered -> Focus(
                "Temple Woodwork and Murals",
                "Kerala temple woodwork",
                "A quiet view of timber roofs, carved brackets, mural surfaces and ritual craft shaped by Kerala temple traditions."
            )
            else -> Focus(
                "Craft Detail Study",
                "Ancient architecture",
                "A detail-led entry highlighting carved thresholds, sculptural programs, sacred geometry and regional building craft."
            )
        }
    }

    private fun significanceFor(site: Site, category: String): String {
        return "${site.name} represents $category within ${site.state}'s heritage landscape. " +
            "Its ${site.architecturalPhrase()} shows how dynastic patronage, sacred ritual and material craft shaped public memory across South India."
    }

    private fun Site.architecturalPhrase(): String {
        return "$style language associated with $dynasty"
    }

    private fun String.toSlug(): String = lowercase()
        .replace(Regex("[^a-z0-9]+"), "-")
        .trim('-')

    private fun String.toWikiPath(): String = URLEncoder
        .encode(replace(" ", "_"), "UTF-8")
        .replace("+", "%20")

    private val sites = listOf(
        Site("Hampi Group of Monuments", "Karnataka", "Vijayanagara", "Vijayanagara granite architecture", "Vijayanagara Empire", 15.3350, 76.4600, "Hampi", "Hampi monuments", "14th-16th century", "A vast UNESCO landscape of temple streets, royal platforms, mandapas and boulder-framed sacred architecture beside the Tungabhadra."),
        Site("Virupaksha Temple Hampi", "Karnataka", "Vijayanagara", "Dravidian and Vijayanagara temple architecture", "Vijayanagara Empire", 15.3358, 76.4628, "Virupaksha Temple, Hampi", "Vijayanagara architecture", "7th century onward", "A living temple whose tall gopura, pillared halls and sacred axis anchor the historic city of Hampi."),
        Site("Vittala Temple Stone Chariot", "Karnataka", "Vijayanagara", "Vijayanagara temple architecture", "Vijayanagara Empire", 15.3422, 76.4755, "Vittala Temple", "Stone carvings", "15th century", "Known for its stone chariot, musical pillars and sculptural mandapas that refine the ceremonial imagination of Vijayanagara art."),
        Site("Hazara Rama Temple", "Karnataka", "Vijayanagara", "Narrative relief architecture", "Vijayanagara Empire", 15.3215, 76.4712, "Hazara Rama Temple", "Stone carvings", "15th century", "Royal enclosure temple famous for Ramayana panels, procession friezes and refined granite relief work."),
        Site("Lotus Mahal Hampi", "Karnataka", "Vijayanagara", "Indo-Islamic court architecture", "Vijayanagara Empire", 15.3242, 76.4698, "Lotus Mahal", "Vijayanagara architecture", "16th century", "A delicate palace pavilion with cusped arches and lotus-like geometry inside the zenana enclosure."),
        Site("Elephant Stables Hampi", "Karnataka", "Vijayanagara", "Vijayanagara court architecture", "Vijayanagara Empire", 15.3246, 76.4705, "Elephant Stables, Hampi", "Royal architecture", "15th-16th century", "A rhythmic row of domed chambers that reveals the scale and courtly organization of the Vijayanagara capital."),
        Site("Hoysaleswara Temple Halebeedu", "Karnataka", "Hassan", "Hoysala architecture", "Hoysala Empire", 13.2124, 75.9940, "Hoysaleswara Temple", "Hoysala architecture", "12th century", "A masterpiece of soapstone carving with dense friezes, deity panels, makara toranas and twin shrines."),
        Site("Kedareshwara Temple Halebeedu", "Karnataka", "Hassan", "Hoysala architecture", "Hoysala Empire", 13.2135, 75.9952, "Kedareshwara Temple, Halebidu", "Hoysala architecture", "13th century", "A compact Hoysala shrine known for star-shaped planning, ornamented walls and graceful stone surface treatment."),
        Site("Chennakeshava Temple Belur", "Karnataka", "Hassan", "Hoysala architecture", "Hoysala Empire", 13.1628, 75.8586, "Chennakeshava Temple, Belur", "Belur carvings", "12th century", "A celebrated Hoysala temple with madanika figures, polished pillars and exquisite narrative sculpture."),
        Site("Veera Narayana Temple Belavadi", "Karnataka", "Chikkamagaluru", "Hoysala architecture", "Hoysala Empire", 13.3477, 75.9722, "Veera Narayana Temple, Belavadi", "Hoysala architecture", "13th century", "A trikuta Hoysala temple with expansive halls, carefully balanced proportions and rich sculptural work."),
        Site("Lakshmi Narasimha Temple Nuggehalli", "Karnataka", "Hassan", "Hoysala architecture", "Hoysala Empire", 13.0088, 76.4956, "Lakshmi Narasimha Temple, Nuggehalli", "Hoysala architecture", "13th century", "An ornate Hoysala shrine with sharply cut wall projections, deity panels and refined decorative bands."),
        Site("Ishvara Temple Arasikere", "Karnataka", "Hassan", "Hoysala architecture", "Hoysala Empire", 13.3140, 76.2570, "Ishvara Temple, Arasikere", "Hoysala architecture", "13th century", "A distinctive Hoysala temple known for its unusual mantapa design and precise stone ornament."),
        Site("Amrutesvara Temple Amruthapura", "Karnataka", "Chikkamagaluru", "Hoysala architecture", "Hoysala Empire", 13.7285, 75.9608, "Amrutesvara Temple, Amruthapura", "Hoysala architecture", "12th century", "A calm Hoysala shrine with carved ceilings, narrative panels and a finely proportioned tower."),
        Site("Chennakesava Temple Somanathapura", "Karnataka", "Mysuru", "Hoysala architecture", "Hoysala Empire", 12.2758, 76.8839, "Chennakesava Temple, Somanathapura", "Hoysala architecture", "13th century", "A star-planned Hoysala temple with three sanctums and an almost lace-like sculptural envelope."),
        Site("Shravanabelagola Gomateshwara", "Karnataka", "Hassan", "Jain monolithic sculpture", "Western Ganga Dynasty", 12.8570, 76.4889, "Gommateshwara statue", "Monolithic sculpture", "10th century", "A monumental Jain image carved from a single granite mass, commanding the hilltop at Shravanabelagola."),
        Site("Badami Cave Temples", "Karnataka", "Bagalkot", "Chalukyan rock cut cave temples", "Early Chalukyas", 15.9149, 75.6768, "Badami cave temples", "Cave temples", "6th-7th century", "Rock-cut cave shrines with Shaiva, Vaishnava and Jain imagery set into red sandstone cliffs."),
        Site("Bhutanatha Temple Badami", "Karnataka", "Bagalkot", "Chalukyan temple architecture", "Early Chalukyas", 15.9142, 75.6820, "Bhutanatha group of temples", "Ancient architecture", "7th-11th century", "A lakeside temple group whose sandstone forms glow against the Agastya tank and Badami cliffs."),
        Site("Pattadakal Group of Monuments", "Karnataka", "Bagalkot", "Chalukyan temple architecture", "Chalukyas of Badami", 15.9487, 75.8160, "Pattadakal", "Pattadakal temples", "7th-8th century", "A UNESCO temple complex where northern and southern temple forms meet in early medieval experimentation."),
        Site("Aihole Durga Temple", "Karnataka", "Bagalkot", "Early Chalukyan architecture", "Chalukyas of Badami", 16.0180, 75.8821, "Durga temple, Aihole", "Ancient architecture", "7th-8th century", "An apsidal temple with sculpted columns and a distinctive ambulatory that records early Deccan temple design."),
        Site("Lad Khan Temple Aihole", "Karnataka", "Bagalkot", "Early Chalukyan architecture", "Chalukyas of Badami", 16.0185, 75.8814, "Lad Khan Temple", "Ancient architecture", "5th-8th century", "One of Aihole's early structural temples, valued for its experimental hall-like form and stone joinery."),
        Site("Gol Gumbaz Bijapur", "Karnataka", "Vijayapura", "Deccan Sultanate architecture", "Adil Shahi dynasty", 16.8302, 75.7367, "Gol Gumbaz", "Monument architecture", "17th century", "A monumental mausoleum with one of the world's largest masonry domes and a celebrated whispering gallery."),
        Site("Bidar Fort", "Karnataka", "Bidar", "Deccan fort architecture", "Bahmani and Barid Shahi dynasties", 17.9148, 77.5301, "Bidar Fort", "Fort architecture", "15th century", "A fortified Deccan complex with palaces, gateways, tile work and layers of medieval court history."),
        Site("Mysore Palace", "Karnataka", "Mysuru", "Indo-Saracenic palace architecture", "Wodeyar dynasty", 12.3052, 76.6552, "Mysore Palace", "Mysore palace carvings", "19th-20th century", "A luminous palace of carved doors, painted ceilings, stained glass and ceremonial royal spaces."),
        Site("Lakkundi Temples", "Karnataka", "Gadag", "Western Chalukyan architecture", "Western Chalukyas", 15.3865, 75.7197, "Lakkundi", "Stone carvings", "11th-12th century", "A historic temple and stepwell town known for refined Western Chalukyan ornament and elegant shrine plans."),
        Site("Doddabasappa Temple Dambal", "Karnataka", "Gadag", "Western Chalukyan architecture", "Western Chalukyas", 15.2820, 75.7608, "Doddabasappa Temple", "Ancient architecture", "12th century", "A star-shaped shrine with rhythmic wall projections and mature Western Chalukyan carving."),
        Site("Madhukeshwara Temple Banavasi", "Karnataka", "Uttara Kannada", "Kadamba temple architecture", "Kadamba dynasty", 14.5385, 75.0158, "Madhukeshwara Temple, Banavasi", "Ancient architecture", "9th century onward", "A revered temple associated with Kadamba heritage, layered with later dynastic additions."),
        Site("Mahakuta Temple Group", "Karnataka", "Bagalkot", "Chalukyan temple architecture", "Early Chalukyas", 15.9006, 75.7044, "Mahakuta group of temples", "Ancient architecture", "6th-7th century", "A sacred cluster of early stone temples and water features near Badami."),
        Site("Chitradurga Fort", "Karnataka", "Chitradurga", "Hill fort architecture", "Nayakas of Chitradurga", 14.2251, 76.3980, "Chitradurga Fort", "Fort architecture", "17th-18th century", "A dramatic hill fort with concentric walls, gateways, temples and defensive stone planning."),
        Site("Aghoreshwara Temple Ikkeri", "Karnataka", "Shivamogga", "Keladi Nayaka architecture", "Keladi Nayakas", 14.0440, 75.0815, "Aghoreshwara Temple, Ikkeri", "Temple architecture", "16th century", "A granite temple blending late medieval Deccan forms with powerful sculptural details."),
        Site("Ranganathaswamy Temple Srirangapatna", "Karnataka", "Mandya", "Dravidian temple architecture", "Ganga, Hoysala and Vijayanagara patrons", 12.4217, 76.6931, "Ranganathaswamy Temple, Srirangapatna", "Temple architecture", "9th century onward", "A major Vaishnava temple whose layered architecture reflects many dynastic patrons."),
        Site("Brihadeeswara Temple Thanjavur", "Tamil Nadu", "Thanjavur", "Chola Dravidian architecture", "Chola dynasty", 10.7828, 79.1318, "Brihadisvara Temple, Thanjavur", "Chola temple sculptures", "11th century", "A grand Chola temple with a soaring vimana, precise granite massing and monumental sacred sculpture."),
        Site("Gangaikonda Cholapuram Temple", "Tamil Nadu", "Ariyalur", "Chola Dravidian architecture", "Chola dynasty", 11.2060, 79.4500, "Gangaikonda Cholapuram", "Chola temple sculptures", "11th century", "A refined imperial Chola temple with sculptural elegance and softer monumental proportions."),
        Site("Airavatesvara Temple Darasuram", "Tamil Nadu", "Thanjavur", "Chola Dravidian architecture", "Chola dynasty", 10.9487, 79.3566, "Airavatesvara Temple", "Chola temple sculptures", "12th century", "A UNESCO Chola temple with chariot-like mandapa forms and exquisite miniature carvings."),
        Site("Shore Temple Mahabalipuram", "Tamil Nadu", "Chengalpattu", "Pallava structural temple architecture", "Pallava dynasty", 12.6165, 80.1996, "Shore Temple", "Mahabalipuram carvings", "8th century", "A sea-facing Pallava temple ensemble whose granite silhouettes frame the Bay of Bengal."),
        Site("Pancha Rathas Mahabalipuram", "Tamil Nadu", "Chengalpattu", "Pallava monolithic architecture", "Pallava dynasty", 12.6090, 80.1914, "Pancha Rathas", "Mahabalipuram carvings", "7th century", "Five monolithic temple forms carved from granite, each exploring a distinct architectural prototype."),
        Site("Arjuna's Penance", "Tamil Nadu", "Chengalpattu", "Pallava relief sculpture", "Pallava dynasty", 12.6160, 80.1920, "Descent of the Ganges (Mahabalipuram)", "Stone carvings", "7th century", "A vast open-air relief alive with ascetics, animals, celestial figures and sacred narrative energy."),
        Site("Meenakshi Amman Temple", "Tamil Nadu", "Madurai", "Dravidian temple architecture", "Pandya and Nayaka patrons", 9.9195, 78.1193, "Meenakshi Temple", "Dravidian architecture", "12th-17th century", "A monumental temple city of gopuras, pillared halls, painted sculpture and devotional urban space."),
        Site("Ranganathaswamy Temple Srirangam", "Tamil Nadu", "Tiruchirappalli", "Dravidian temple architecture", "Chola, Pandya, Hoysala and Vijayanagara patrons", 10.8624, 78.6908, "Ranganathaswamy Temple, Srirangam", "Dravidian architecture", "Medieval period", "One of the largest functioning temple complexes, structured through vast prakaras and towering gopuras."),
        Site("Nataraja Temple Chidambaram", "Tamil Nadu", "Cuddalore", "Chola Dravidian architecture", "Chola dynasty", 11.3995, 79.6936, "Thillai Nataraja Temple, Chidambaram", "Chola temple sculptures", "10th-13th century", "A major Shaiva temple centered on Nataraja, sacred space, bronze tradition and Chola ritual culture."),
        Site("Ramanathaswamy Temple Rameswaram", "Tamil Nadu", "Ramanathapuram", "Dravidian corridor architecture", "Pandya and Sethupathi patrons", 9.2881, 79.3174, "Ramanathaswamy Temple", "Dravidian architecture", "12th-17th century", "Famous for immense corridors, rhythmic pillars and a coastal pilgrimage landscape."),
        Site("Kailasanathar Temple Kanchipuram", "Tamil Nadu", "Kanchipuram", "Pallava temple architecture", "Pallava dynasty", 12.8413, 79.6899, "Kailasanathar Temple, Kanchipuram", "Ancient architecture", "8th century", "A sandstone Pallava temple with early structural forms, sculpted niches and devotional reliefs."),
        Site("Ekambareswarar Temple Kanchipuram", "Tamil Nadu", "Kanchipuram", "Dravidian temple architecture", "Pallava, Chola and Vijayanagara patrons", 12.8474, 79.6997, "Ekambareswarar Temple", "Dravidian architecture", "Medieval period", "A vast Shaiva temple complex known for gopura scale, sacred tree traditions and layered patronage."),
        Site("Varadharaja Perumal Temple", "Tamil Nadu", "Kanchipuram", "Dravidian temple architecture", "Chola and Vijayanagara patrons", 12.8194, 79.7226, "Varadharaja Perumal Temple, Kanchipuram", "Dravidian architecture", "11th-16th century", "A major Vaishnava temple with sculpted halls, ritual tanks and refined stone craft."),
        Site("Thirumalai Nayakkar Mahal", "Tamil Nadu", "Madurai", "Nayaka palace architecture", "Madurai Nayaks", 9.9167, 78.1219, "Thirumalai Nayakkar Mahal", "Palace architecture", "17th century", "A palace of grand arches, stucco ornament and theatrical courtly volume."),
        Site("Rockfort Temple Tiruchirappalli", "Tamil Nadu", "Tiruchirappalli", "Rock cut and hill temple architecture", "Pallava, Chola and Nayaka patrons", 10.8267, 78.6966, "Tiruchirappalli Rock Fort", "Ancient architecture", "Medieval period", "A temple and fort complex rising from an ancient rock outcrop above the city."),
        Site("Jambukeswarar Temple Thiruvanaikaval", "Tamil Nadu", "Tiruchirappalli", "Dravidian temple architecture", "Chola dynasty", 10.8530, 78.7050, "Jambukeswarar Temple, Thiruvanaikaval", "Chola temple sculptures", "Early medieval period", "A water-element Shaiva temple with serene enclosures, sculpture and ritual continuity."),
        Site("Nellaiappar Temple Tirunelveli", "Tamil Nadu", "Tirunelveli", "Dravidian temple architecture", "Pandya and Nayaka patrons", 8.7280, 77.6938, "Nellaiappar Temple", "Dravidian architecture", "Medieval period", "A large temple complex with musical pillars, linked shrines and rich southern sculptural traditions."),
        Site("Padmanabhaswamy Temple", "Kerala", "Thiruvananthapuram", "Kerala and Dravidian temple architecture", "Travancore royal house", 8.4828, 76.9436, "Padmanabhaswamy Temple", "Kerala temple art", "Medieval to early modern", "A major temple blending Kerala roof forms, Dravidian gopura presence and royal ritual history."),
        Site("Vadakkunnathan Temple", "Kerala", "Thrissur", "Kerala temple architecture and murals", "Chera and later Kerala patrons", 10.5276, 76.2144, "Vadakkunnathan Temple", "Kerala temple woodwork", "Ancient to medieval", "A serene temple complex known for timber architecture, murals, koothambalam and sacred groves."),
        Site("Guruvayur Temple", "Kerala", "Thrissur", "Kerala temple architecture", "Zamorin and local patrons", 10.5946, 76.0411, "Guruvayur Temple", "Kerala temple art", "Medieval period", "A major Krishna temple whose ritual, woodwork and mural traditions shape Kerala devotional culture."),
        Site("Ettumanoor Mahadeva Temple", "Kerala", "Kottayam", "Kerala temple architecture and murals", "Travancore and local patrons", 9.6703, 76.5625, "Ettumanoor Mahadevar Temple", "Kerala temple woodwork", "16th century", "Renowned for murals, metal lamps, timber roof craft and a powerful Shaiva ritual setting."),
        Site("Mattancherry Palace Murals", "Kerala", "Ernakulam", "Kerala palace and mural tradition", "Cochin royal house", 9.9576, 76.2596, "Mattancherry Palace", "Kerala mural art", "16th century", "A palace museum with murals, carved ceilings and royal ceremonial rooms in Kochi's heritage quarter."),
        Site("Padmanabhapuram Palace", "Kerala", "Kanyakumari", "Kerala timber palace architecture", "Travancore royal house", 8.2510, 77.3266, "Padmanabhapuram Palace", "Kerala temple woodwork", "16th-18th century", "A timber palace celebrated for carved ceilings, polished floors, murals and refined wood joinery."),
        Site("Ambalappuzha Sree Krishna Temple", "Kerala", "Alappuzha", "Kerala temple architecture", "Chembakassery rulers", 9.3896, 76.3667, "Ambalappuzha Sree Krishna Swamy Temple", "Kerala temple art", "17th century", "A temple known for Kerala ritual culture, timber details and a graceful coastal architectural setting."),
        Site("Kaviyoor Mahadeva Temple", "Kerala", "Pathanamthitta", "Kerala temple architecture", "Chera and later Kerala patrons", 9.3871, 76.6078, "Kaviyoor Mahadevar Temple", "Kerala temple woodwork", "Medieval period", "A hilltop Kerala temple with copper-roofed forms, woodwork and ancient sculptural remains."),
        Site("Lepakshi Veerabhadra Temple", "Andhra Pradesh", "Sri Sathya Sai", "Vijayanagara temple architecture", "Vijayanagara Empire", 13.8047, 77.6089, "Veerabhadra Temple, Lepakshi", "Andhra temple architecture", "16th century", "A Vijayanagara temple famed for mural ceilings, carved pillars, a hanging pillar and the great Nandi."),
        Site("Srikalahasteeswara Temple", "Andhra Pradesh", "Tirupati", "Dravidian temple architecture", "Chola and Vijayanagara patrons", 13.7498, 79.6984, "Srikalahasteeswara temple", "Andhra temple architecture", "Medieval period", "A major Shaiva temple associated with the wind element and richly layered Dravidian additions."),
        Site("Simhachalam Temple", "Andhra Pradesh", "Visakhapatnam", "Kalinga and Dravidian temple architecture", "Eastern Ganga and Vijayanagara patrons", 17.7665, 83.2506, "Simhachalam Temple", "Andhra temple architecture", "11th century onward", "A hill temple combining Kalinga forms, sculpted stonework and Vaishnava ritual traditions."),
        Site("Amaravati Stupa", "Andhra Pradesh", "Palnadu", "Buddhist stupa sculpture", "Satavahana and Ikshvaku patrons", 16.5726, 80.3575, "Amaravati Stupa", "Ancient sculpture", "3rd century BCE onward", "A major Buddhist stupa site once famed for narrative limestone relief panels and sacred railing sculpture."),
        Site("Undavalli Caves", "Andhra Pradesh", "Guntur", "Rock cut cave architecture", "Vishnukundina patrons", 16.4952, 80.5806, "Undavalli Caves", "Cave temples", "4th-5th century", "Rock-cut caves with pillared halls and a monumental reclining Vishnu image carved into the hill."),
        Site("Kanaka Durga Temple Vijayawada", "Andhra Pradesh", "NTR", "Dravidian temple architecture", "Regional dynastic patrons", 16.5170, 80.6167, "Kanaka Durga Temple", "Andhra temple architecture", "Medieval period", "A hilltop temple overlooking the Krishna River, central to the sacred geography of Vijayawada."),
        Site("Ahobilam Narasimha Temples", "Andhra Pradesh", "Nandyal", "Dravidian and forest temple architecture", "Vijayanagara and regional patrons", 15.1333, 78.7167, "Ahobilam", "Andhra temple architecture", "Medieval period", "A dramatic group of Narasimha shrines set in the Nallamala hills with stone, cave and pilgrimage routes."),
        Site("Draksharamam Bhimeswara Temple", "Andhra Pradesh", "Konaseema", "Eastern Chalukyan temple architecture", "Eastern Chalukyas", 16.7915, 82.0635, "Draksharama", "Andhra temple architecture", "9th-10th century", "A Pancharama Shaiva temple with powerful stone massing and layered sacred history."),
        Site("Vontimitta Kodandarama Temple", "Andhra Pradesh", "Kadapa", "Vijayanagara temple architecture", "Vijayanagara Empire", 14.4074, 79.0278, "Kodandarama Temple, Vontimitta", "Andhra temple architecture", "16th century", "A graceful temple with sculpted mandapas, impressive gopura and Ramayana devotional associations."),
        Site("Tirumala Venkateswara Temple", "Andhra Pradesh", "Tirupati", "Dravidian temple architecture", "Pallava, Chola, Vijayanagara and later patrons", 13.6833, 79.3478, "Venkateswara Temple, Tirumala", "Andhra temple architecture", "Medieval period", "One of India's most visited temples, shaped by centuries of patronage, ritual and gold-covered sacred architecture."),
        Site("Gandikota Fort", "Andhra Pradesh", "Kadapa", "Fort and temple architecture", "Pemmasani Nayakas", 14.8140, 78.2847, "Gandikota", "Fort architecture", "13th-17th century", "A canyon fort on the Pennar River with gateways, temples, mosque ruins and dramatic stone ramparts."),
        Site("Ramappa Temple", "Telangana", "Mulugu", "Kakatiya temple architecture", "Kakatiya dynasty", 18.2593, 79.9432, "Ramappa Temple", "Telangana Kakatiya architecture", "13th century", "A UNESCO Kakatiya temple famed for floating bricks, star plan, carved brackets and expressive dance figures."),
        Site("Warangal Fort", "Telangana", "Hanamkonda", "Kakatiya fort and gateway architecture", "Kakatiya dynasty", 17.9618, 79.5941, "Warangal Fort", "Telangana Kakatiya architecture", "13th century", "A fortified Kakatiya complex with monumental toranas, sculpted fragments and royal sacred memory."),
        Site("Thousand Pillar Temple", "Telangana", "Hanamkonda", "Kakatiya temple architecture", "Kakatiya dynasty", 18.0037, 79.5747, "Thousand Pillar Temple", "Telangana Kakatiya architecture", "12th century", "A polished Kakatiya temple with clustered pillars, sculptural details and a famous Nandi."),
        Site("Bhadrakali Temple Warangal", "Telangana", "Hanamkonda", "Kakatiya and regional temple architecture", "Kakatiya dynasty", 17.9936, 79.5826, "Bhadrakali Temple, Warangal", "Telangana heritage", "7th century onward", "A lakeside goddess temple with ancient roots and later Kakatiya associations."),
        Site("Alampur Navabrahma Temples", "Telangana", "Jogulamba Gadwal", "Badami Chalukyan temple architecture", "Chalukyas of Badami", 15.8798, 78.1335, "Alampur Navabrahma Temples", "Telangana heritage", "7th-8th century", "A cluster of early Chalukyan temples near the Tungabhadra and Krishna confluence."),
        Site("Keesaragutta Temple", "Telangana", "Medchal-Malkajgiri", "Regional temple architecture", "Vishnukundina and later patrons", 17.5280, 78.6652, "Keesaragutta Temple", "Telangana heritage", "Ancient to medieval", "A hill shrine associated with Shaiva worship and early temple remains near Hyderabad."),
        Site("Golconda Fort", "Telangana", "Hyderabad", "Deccan fort architecture", "Qutb Shahi dynasty", 17.3833, 78.4011, "Golconda", "Fort architecture", "16th century", "A great Deccan fort with acoustic engineering, palaces, gateways and layered sultanate history."),
        Site("Charminar", "Telangana", "Hyderabad", "Indo-Islamic monument architecture", "Qutb Shahi dynasty", 17.3616, 78.4747, "Charminar", "Monument architecture", "16th century", "Hyderabad's iconic four-minaret monument, marking an urban and ceremonial center of the Qutb Shahi city."),
        Site("Qutb Shahi Tombs", "Telangana", "Hyderabad", "Deccan Sultanate funerary architecture", "Qutb Shahi dynasty", 17.3950, 78.3968, "Qutb Shahi tombs", "Monument architecture", "16th-17th century", "A garden necropolis of domed tombs, stucco ornament and Deccan courtly architecture."),
        Site("Basar Saraswathi Temple", "Telangana", "Nirmal", "Regional temple architecture", "Chalukya and local patrons", 18.8791, 77.9511, "Gnana Saraswati Temple, Basar", "Telangana heritage", "Medieval period", "A revered Saraswathi shrine on the Godavari, associated with learning and pilgrimage."),
        Site("Elephanta Caves", "Maharashtra", "Mumbai", "Rock cut cave sculpture", "Kalachuri and early medieval patrons", 18.9633, 72.9315, "Elephanta Caves", "Elephanta cave sculptures", "5th-6th century", "A UNESCO cave complex with monumental Shaiva reliefs including the celebrated three-faced Maheshmurti."),
        Site("Ajanta Caves", "Maharashtra", "Aurangabad", "Buddhist rock cut caves and murals", "Satavahana and Vakataka patrons", 20.5519, 75.7033, "Ajanta Caves", "Cave temples", "2nd century BCE-6th century CE", "A crescent of Buddhist caves renowned for murals, sculpted chaityas, viharas and sacred narrative painting."),
        Site("Ellora Caves", "Maharashtra", "Aurangabad", "Rock cut cave architecture", "Rashtrakuta and later patrons", 20.0268, 75.1793, "Ellora Caves", "Cave temples", "6th-10th century", "A vast rock-cut complex where Buddhist, Hindu and Jain excavations stand in remarkable proximity."),
        Site("Kailasa Temple Ellora", "Maharashtra", "Aurangabad", "Monolithic rock cut architecture", "Rashtrakuta dynasty", 20.0237, 75.1794, "Kailasa Temple, Ellora", "Cave temples", "8th century", "A monolithic temple carved downward from basalt, one of the great engineering achievements of Indian art."),
        Site("Daulatabad Fort", "Maharashtra", "Aurangabad", "Hill fort architecture", "Yadava and Deccan Sultanate patrons", 19.9429, 75.2139, "Daulatabad Fort", "Fort architecture", "12th century onward", "A formidable hill fort with defensive passages, gates, moats and Deccan strategic history."),
        Site("Bibi Ka Maqbara", "Maharashtra", "Aurangabad", "Mughal funerary architecture", "Mughal Empire", 19.9012, 75.3206, "Bibi Ka Maqbara", "Monument architecture", "17th century", "A marble and basalt mausoleum with garden planning, delicate ornament and Deccan Mughal patronage."),
        Site("Grishneshwar Temple", "Maharashtra", "Aurangabad", "Maratha temple architecture", "Maratha patrons", 20.0247, 75.1694, "Grishneshwar Temple", "Temple architecture", "18th century", "A Jyotirlinga temple near Ellora with carved stonework and late medieval sacred continuity."),
        Site("Aundha Nagnath Temple", "Maharashtra", "Hingoli", "Hemadpanti temple architecture", "Yadava dynasty", 19.5378, 77.0422, "Aundha Nagnath Temple", "Ancient architecture", "13th century", "A Shaiva temple associated with Hemadpanti stone construction and pilgrimage tradition."),
        Site("Markanda Mahadev Temple", "Maharashtra", "Gadchiroli", "Hemadpanti temple architecture", "Yadava dynasty", 20.1855, 79.9887, "Markanda Mahadev, Chamorshi", "Stone carvings", "12th century", "A temple group sometimes called the Khajuraho of Vidarbha for its sculptural surface richness."),
        Site("Pataleshwar Caves Pune", "Maharashtra", "Pune", "Rock cut cave temple", "Rashtrakuta period patrons", 18.5266, 73.8478, "Pataleshwar", "Cave temples", "8th century", "A basalt rock-cut shrine with a circular Nandi mandapa and quiet urban sacred presence."),
        Site("Bhaja Caves", "Maharashtra", "Pune", "Buddhist rock cut cave architecture", "Satavahana period patrons", 18.7283, 73.4812, "Bhaja Caves", "Cave temples", "2nd century BCE", "Early Buddhist caves with a chaitya hall, stupas and timber-inspired stone carving."),
        Site("Karla Caves", "Maharashtra", "Pune", "Buddhist rock cut cave architecture", "Satavahana period patrons", 18.7833, 73.4708, "Karla Caves", "Cave temples", "2nd century BCE-5th century CE", "A major Buddhist chaitya hall with grand pillars, ribbed ceiling memory and sculpted entrance forms."),
        Site("Kanheri Caves", "Maharashtra", "Mumbai Suburban", "Buddhist rock cut caves", "Satavahana and later patrons", 19.2077, 72.9068, "Kanheri Caves", "Cave temples", "1st century BCE onward", "A large monastic cave network in basalt hills with cells, stupas, cisterns and relief sculpture."),
        Site("Pandavleni Caves", "Maharashtra", "Nashik", "Buddhist rock cut caves", "Satavahana and Western Kshatrapa patrons", 19.9440, 73.7480, "Pandavleni Caves", "Cave temples", "1st century BCE-3rd century CE", "A hill range of Buddhist excavations with inscriptions, cells, chaitya forms and sculpted facades.")
    )
}

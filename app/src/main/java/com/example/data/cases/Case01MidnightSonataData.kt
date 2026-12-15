package com.example.data.cases

import com.example.core.model.AmbientMood
import com.example.core.model.CaseDefinition
import com.example.core.model.DeductionOption
import com.example.core.model.DeductionPuzzleDefinition
import com.example.core.model.DialogueChoice
import com.example.core.model.DialogueNode
import com.example.core.model.EvidenceCategory
import com.example.core.model.EvidenceDefinition
import com.example.core.model.EvidenceReaction
import com.example.core.model.ForensicVisualType
import com.example.core.model.HotspotCategory
import com.example.core.model.HotspotDefinition
import com.example.core.model.HotspotOverlayStyle
import com.example.core.model.JournalEntryDefinition
import com.example.core.model.LocationDefinition
import com.example.core.model.NormalizedPoint
import com.example.core.model.NormalizedRect
import com.example.core.model.SuspectDefinition
import com.example.core.model.SuspectTraitDefinition
import com.example.core.model.UnlockRequirement

object Case01MidnightSonataData {

    val definition = CaseDefinition(
        id = "case_01_midnight_sonata",
        caseNumber = "CASE #01",
        title = "Nocturne in Apartment 4B",
        subtitle = "Locked-Room Assault & Art Forgery",
        synopsis = "Art dealer Julian Mercer was knocked out inside his chained apartment at 11:42 PM. Neighbor Elena Vance called the building super at 11:50 PM after hearing glass break, and the super cut the door chain to let you in. Find out who attacked Julian, why, and how they got out.",
        victimName = "Julian Mercer",
        victimBio = "48 · Art dealer and collector. Careful with his records, and recently caught his partner Marcus Thorne selling fake paintings.",
        incidentTime = "11:42 PM · Oct 14",
        startingLocationId = "loc_living_room",
        locations = listOf(
            LocationDefinition(
                id = "loc_living_room",
                name = "Apt. 4B — Living Room",
                shortLabel = "Living Room",
                zoneLabel = "Main Room",
                description = "Rain lashes the tall window while a green desk lamp lights the room. Julian Mercer lies unconscious beside the crimson rug amid spilled wine, scattered papers, and an overturned table.",
                sceneAssetId = "scene_apartment_main",
                ambientMood = AmbientMood.RAINY_LAMPLIGHT,
                initiallyUnlocked = true,
                mapCoordinates = NormalizedPoint(0.32f, 0.56f),
                hotspots = listOf(
                    HotspotDefinition(
                        id = "hs_victim_julian",
                        title = "Julian Mercer",
                        category = HotspotCategory.FORENSIC_TRACE,
                        normalizedBounds = NormalizedRect(0.58f, 0.75f, 0.89f, 0.95f),
                        anchorPoint = NormalizedPoint(0.76f, 0.84f),
                        overlayStyle = HotspotOverlayStyle.FORENSIC_TRACE,
                        forensicVisualType = ForensicVisualType.VICTIM_SCENE,
                        initialDescription = "Julian Mercer lies unconscious on the wood floor. His breathing is steady, there is no bleeding, and paramedics are on their way up.",
                        inspectionDetail = "Julian has a dark bruise along his jaw from a hard blow. His shirt cuff is torn and splashed with red wine—he grabbed his attacker's jacket as he went down.",
                        uvRevealNote = "UV light catches grey suit wool threads in his torn shirt cuff and tiny orange rust flakes near his shoe.",
                        unlocksJournalEntryIds = listOf("jr_victim_examined"),
                        postCollectionDescription = "Julian is breathing steadily while paramedics arrive. His torn cuff holds grey suit fibers."
                    ),
                    HotspotDefinition(
                        id = "hs_desk_blotter",
                        title = "Desk Blotter",
                        category = HotspotCategory.OBJECT,
                        normalizedBounds = NormalizedRect(0.02f, 0.48f, 0.26f, 0.69f),
                        anchorPoint = NormalizedPoint(0.14f, 0.57f),
                        overlayStyle = HotspotOverlayStyle.BRASS_PULSE,
                        forensicVisualType = ForensicVisualType.CONCERT_PROGRAM,
                        initialDescription = "Julian's heavy wood desk under the green lamp. A torn concert program rests beside an uncapped ink pen.",
                        inspectionDetail = "You pick up the torn concert program. Blue ink along the margin reads: '11:42 PM — Don't leave before we settle this.'",
                        uvRevealNote = "UV light shows pen marks pressed from the sheet above: 'M.T. owes $180,000 by midnight.'",
                        grantsEvidenceIds = listOf("ev_concert_program"),
                        unlocksJournalEntryIds = listOf("jr_desk_meeting"),
                        postCollectionDescription = "You checked the desk blotter. The bottom middle drawer is still locked."
                    ),
                    HotspotDefinition(
                        id = "hs_desk_drawer",
                        title = "Locked Desk Drawer",
                        category = HotspotCategory.LOCKED_CONTAINER,
                        normalizedBounds = NormalizedRect(0.02f, 0.70f, 0.25f, 0.92f),
                        anchorPoint = NormalizedPoint(0.13f, 0.80f),
                        overlayStyle = HotspotOverlayStyle.LOCK_GLYPH,
                        forensicVisualType = ForensicVisualType.PROVENANCE_LEDGER,
                        initialDescription = "The deep desk drawer is secured with a small brass lock. Fresh scratch marks surround the keyhole.",
                        inspectionDetail = "The small brass key turns the lock. Inside lies a red account book and a heavy iron key stamped 'STUDY'.",
                        uvRevealNote = "UV light shows faint paint-thinner smudges along the book spine—common in an art studio.",
                        requiredEvidenceId = "ev_brass_key",
                        lockedHint = "Locked with a small brass lock. Search the living room for a matching brass key.",
                        grantsEvidenceIds = listOf("ev_provenance_ledger", "ev_study_key"),
                        unlocksJournalEntryIds = listOf("jr_ledger_forgeries"),
                        postCollectionDescription = "The unlocked desk drawer held the Red Account Book and the Iron Study Key."
                    ),
                    HotspotDefinition(
                        id = "hs_gramophone",
                        title = "Brass Gramophone",
                        category = HotspotCategory.OBJECT,
                        normalizedBounds = NormalizedRect(0.24f, 0.36f, 0.40f, 0.60f),
                        anchorPoint = NormalizedPoint(0.32f, 0.48f),
                        overlayStyle = HotspotOverlayStyle.BRASS_PULSE,
                        forensicVisualType = ForensicVisualType.VINYL_RECORD,
                        initialDescription = "A vintage brass-horn record player with an open record box beside it. The needle sits awkwardly across a scratched black record.",
                        inspectionDetail = "Someone cranked the Chopin record loud to cover an argument, then knocked the needle aside in the struggle. Beneath the green felt mat sits an ornate brass desk key.",
                        uvRevealNote = "UV light reveals a fresh silver cufflink scratch on the wooden lid edge.",
                        grantsEvidenceIds = listOf("ev_vinyl_record", "ev_brass_key"),
                        unlocksJournalEntryIds = listOf("jr_brass_key"),
                        postCollectionDescription = "The record player has been searched; you have both the scratched record and the brass key."
                    ),
                    HotspotDefinition(
                        id = "hs_wine_glass",
                        title = "Broken Wine Glass",
                        category = HotspotCategory.FORENSIC_TRACE,
                        normalizedBounds = NormalizedRect(0.39f, 0.66f, 0.56f, 0.86f),
                        anchorPoint = NormalizedPoint(0.47f, 0.75f),
                        overlayStyle = HotspotOverlayStyle.FORENSIC_TRACE,
                        forensicVisualType = ForensicVisualType.CRYSTAL_GLASS,
                        initialDescription = "A crystal wine glass lies broken in a dark red wine stain on the rug, surrounded by glass shards and scattered desk papers.",
                        inspectionDetail = "You pick up the broken glass carefully. Tiny white grains cling inside the bowl—someone slipped something into Julian's wine.",
                        uvRevealNote = "UV light makes the grains glow bright blue—a strong sleeping drug mixed into the wine.",
                        grantsEvidenceIds = listOf("ev_crystal_glass"),
                        unlocksJournalEntryIds = listOf("jr_sedative_wine"),
                        postCollectionDescription = "The drugged wine glass is stored safely in Evidence."
                    ),
                    HotspotDefinition(
                        id = "hs_telephone",
                        title = "Telephone & Note Pad",
                        category = HotspotCategory.OBJECT,
                        normalizedBounds = NormalizedRect(0.49f, 0.43f, 0.58f, 0.54f),
                        anchorPoint = NormalizedPoint(0.535f, 0.48f),
                        overlayStyle = HotspotOverlayStyle.BRASS_PULSE,
                        forensicVisualType = ForensicVisualType.TELEPHONE_MEMO,
                        initialDescription = "A black rotary phone on the corner stand, next to a spiral note pad.",
                        inspectionDetail = "Julian wrote two notes on the pad: '11:15 PM — M.T. downstairs, buzz him up' and '11:35 PM — M.T. won't pay. Call D.A. in morning.'",
                        uvRevealNote = "UV light shows zero fingerprints on the handle—when Julian reached for the phone around 11:40 PM, his attacker knocked it away and wiped it clean.",
                        grantsEvidenceIds = listOf("ev_telephone_memo"),
                        unlocksSuspectIds = listOf("suspect_marcus"),
                        unlocksJournalEntryIds = listOf("jr_marcus_summoned"),
                        postCollectionDescription = "The note pad shows Marcus Thorne ('M.T.') arrived at 11:15 PM, and someone wiped the phone after 11:35 PM."
                    ),
                    HotspotDefinition(
                        id = "hs_side_table",
                        title = "Overturned Side Table",
                        category = HotspotCategory.FORENSIC_TRACE,
                        normalizedBounds = NormalizedRect(0.57f, 0.58f, 0.72f, 0.82f),
                        anchorPoint = NormalizedPoint(0.64f, 0.70f),
                        overlayStyle = HotspotOverlayStyle.FORENSIC_TRACE,
                        forensicVisualType = ForensicVisualType.SHATTERED_WATCH,
                        initialDescription = "A wood side table knocked onto its side next to the armchair, with a fallen seat cushion and scattered silver tray.",
                        inspectionDetail = "Pinned under the table leg is Julian's silver wristwatch. Its glass cracked on impact, stopping the hands at exactly 11:42 PM.",
                        uvRevealNote = "UV light reveals tiny grey wool threads from a suit jacket caught inside the broken watch clasp.",
                        grantsEvidenceIds = listOf("ev_shattered_watch"),
                        unlocksJournalEntryIds = listOf("jr_time_of_struggle"),
                        postCollectionDescription = "Julian's broken watch (stopped at 11:42 PM) is saved in Evidence."
                    ),
                    HotspotDefinition(
                        id = "hs_coat_rack",
                        title = "Brass Coat Rack",
                        category = HotspotCategory.OBJECT,
                        normalizedBounds = NormalizedRect(0.72f, 0.33f, 0.82f, 0.74f),
                        anchorPoint = NormalizedPoint(0.765f, 0.48f),
                        overlayStyle = HotspotOverlayStyle.BRASS_PULSE,
                        forensicVisualType = ForensicVisualType.CLEANING_STUB,
                        initialDescription = "A tall brass coat stand holding Julian's grey hat on top and a damp dark trench coat hanging below it.",
                        inspectionDetail = "Inside the trench coat pocket is a dry-cleaning receipt for 'Elena Vance' from Vance Conservatory Cleaners, showing she left her coat here earlier tonight.",
                        uvRevealNote = "UV light shows older rainwater spots along the coat shoulders—worn in the 9:30 PM rain, two hours before the attack.",
                        grantsEvidenceIds = listOf("ev_cleaning_stub"),
                        unlocksJournalEntryIds = listOf("jr_elena_coat"),
                        postCollectionDescription = "Elena's dry-cleaning receipt from the coat pocket is in Evidence."
                    ),
                    HotspotDefinition(
                        id = "hs_crooked_portrait",
                        title = "Crooked Portrait",
                        category = HotspotCategory.OBJECT,
                        normalizedBounds = NormalizedRect(0.75f, 0.11f, 0.86f, 0.32f),
                        anchorPoint = NormalizedPoint(0.805f, 0.21f),
                        overlayStyle = HotspotOverlayStyle.BRASS_PULSE,
                        forensicVisualType = ForensicVisualType.CROOKED_PORTRAIT,
                        initialDescription = "A framed oil portrait hangs crooked above the coat rack, as if someone pulled it away from the wall.",
                        inspectionDetail = "Behind the frame, Julian wrote a faint pencil reminder: 'Safe = Settlement Time (11:42).' The settlement time on his program matches the exact minute his watch broke.",
                        uvRevealNote = "UV light shows dusty handprints along the bottom edge—the attacker checked behind this painting first while hunting for the wall safe.",
                        unlocksJournalEntryIds = listOf("jr_safe_hint"),
                        setsFlag = "flag_found_safe_hint",
                        postCollectionDescription = "Julian's pencil note behind the portrait says: 'Safe = Settlement Time (11:42).'"
                    ),
                    HotspotDefinition(
                        id = "hs_study_door",
                        title = "Oak Study Door",
                        category = HotspotCategory.DOORWAY,
                        normalizedBounds = NormalizedRect(0.87f, 0.22f, 0.99f, 0.86f),
                        anchorPoint = NormalizedPoint(0.92f, 0.54f),
                        overlayStyle = HotspotOverlayStyle.DOOR_ARROW,
                        forensicVisualType = ForensicVisualType.OAK_DOOR,
                        initialDescription = "A heavy oak door leading into Julian's private study and balcony.",
                        inspectionDetail = "You turn Julian's spare Iron Study Key in the lock. With a sharp metallic click, the door swings open into the chilly study.",
                        uvRevealNote = "UV light traces damp glove smudges around the doorknob and latch.",
                        requiredEvidenceId = "ev_study_key",
                        lockedHint = "This heavy door locked automatically from inside when the attacker slipped into the study. Search Julian's locked desk drawer for his spare Study Key.",
                        unlocksLocationId = "loc_study_balcony",
                        unlocksJournalEntryIds = listOf("jr_study_unlocked"),
                        postCollectionDescription = "The Oak Study Door is open. You can step into the Private Study & Balcony."
                    )
                )
            ),
            LocationDefinition(
                id = "loc_study_balcony",
                name = "Apt. 4B — Private Study & Balcony",
                shortLabel = "Private Study",
                zoneLabel = "Study",
                description = "Bookshelves line a dark study where balcony doors stand open to the storm. Wet boot prints lead from an open wall safe out onto the iron balcony.",
                sceneAssetId = "scene_study_balcony",
                ambientMood = AmbientMood.STUDY_MOONLIGHT,
                initiallyUnlocked = false,
                unlockRequirement = UnlockRequirement(
                    requiredEvidenceId = "ev_study_key",
                    hintText = "Unlock the Oak Study Door in the Living Room using the Iron Study Key."
                ),
                mapCoordinates = NormalizedPoint(0.70f, 0.44f),
                hotspots = listOf(
                    HotspotDefinition(
                        id = "hs_wall_safe",
                        title = "Hidden Wall Safe",
                        category = HotspotCategory.SAFE_KEYPAD,
                        normalizedBounds = NormalizedRect(0.18f, 0.22f, 0.32f, 0.58f),
                        anchorPoint = NormalizedPoint(0.25f, 0.40f),
                        overlayStyle = HotspotOverlayStyle.LOCK_GLYPH,
                        forensicVisualType = ForensicVisualType.WALL_SAFE,
                        initialDescription = "Behind a swung-open painting sits a steel wall safe with a 4-digit keypad.",
                        inspectionDetail = "Entering 1-1-4-2 unlocks the steel safe! Inside rests a signed, notarized statement naming Marcus Thorne in three fake art sales—addressed to the District Attorney.",
                        uvRevealNote = "UV light highlights powder smudges on keys 1, 2, and 4—someone else opened this safe tonight.",
                        safeCode = "1142",
                        lockedHint = "Needs a 4-digit code. Remember Julian's note behind the crooked portrait and his 11:42 PM settlement deadline.",
                        grantsEvidenceIds = listOf("ev_police_affidavit"),
                        unlocksJournalEntryIds = listOf("jr_affidavit_found"),
                        postCollectionDescription = "The wall safe stands open; the Signed Fraud Statement is in your Evidence."
                    ),
                    HotspotDefinition(
                        id = "hs_footprints",
                        title = "Wet Boot Prints",
                        category = HotspotCategory.FORENSIC_TRACE,
                        normalizedBounds = NormalizedRect(0.35f, 0.66f, 0.61f, 0.95f),
                        anchorPoint = NormalizedPoint(0.48f, 0.80f),
                        overlayStyle = HotspotOverlayStyle.FORENSIC_TRACE,
                        forensicVisualType = ForensicVisualType.BOOT_FOOTPRINT,
                        initialDescription = "Wet, gritty footprints lead across the wood floor from the wall safe out through the open balcony doors.",
                        inspectionDetail = "Men's size-10 dress boot prints with a worn right heel and orange rust flakes from the outside fire escape. That explains the locked room: the attacker slid the hallway door chain from inside, locked the study door behind him, and climbed down the fire escape.",
                        uvRevealNote = "UV light picks up pale stone grit from the alley below the fire escape.",
                        grantsEvidenceIds = listOf("ev_boot_footprint"),
                        unlocksJournalEntryIds = listOf("jr_balcony_escape"),
                        postCollectionDescription = "Size-10 boot prints logged. The attacker chained the hall door, locked the study behind him, and escaped down the fire escape."
                    ),
                    HotspotDefinition(
                        id = "hs_drafting_table",
                        title = "Work Table & Camera",
                        category = HotspotCategory.OBJECT,
                        normalizedBounds = NormalizedRect(0.58f, 0.44f, 0.78f, 0.66f),
                        anchorPoint = NormalizedPoint(0.68f, 0.54f),
                        overlayStyle = HotspotOverlayStyle.BRASS_PULSE,
                        forensicVisualType = ForensicVisualType.UV_PHOTOGRAPH,
                        initialDescription = "Julian's work table holds a camera, magnifying glass, and darkroom photos.",
                        inspectionDetail = "Under the magnifying glass is a UV close-up photo showing a fake 1800s painter's signature painted over modern primer.",
                        uvRevealNote = "UV light reveals Julian's stamp on the back: 'Exhibit A — Thorne Gallery Forgery.'",
                        grantsEvidenceIds = listOf("ev_uv_photograph"),
                        unlocksJournalEntryIds = listOf("jr_uv_proof"),
                        postCollectionDescription = "Julian's UV Forgery Photo is saved in Evidence."
                    ),
                    HotspotDefinition(
                        id = "hs_balcony_ashtray",
                        title = "Balcony Ashtray",
                        category = HotspotCategory.FORENSIC_TRACE,
                        normalizedBounds = NormalizedRect(0.65f, 0.58f, 0.86f, 0.92f),
                        anchorPoint = NormalizedPoint(0.75f, 0.72f),
                        overlayStyle = HotspotOverlayStyle.FORENSIC_TRACE,
                        forensicVisualType = ForensicVisualType.TURKISH_CIGARETTE,
                        initialDescription = "Beside the wet iron railing sits a brass ashtray with a half-smoked cigarette and an amber whiskey glass.",
                        inspectionDetail = "The gold-tipped filter is an imported Turkish cigarette, put out hastily in the rain.",
                        uvRevealNote = "UV light picks up clove oil and fresh saliva—it was smoked on this balcony within the past hour.",
                        grantsEvidenceIds = listOf("ev_turkish_cigarette"),
                        unlocksJournalEntryIds = listOf("jr_turkish_smoke"),
                        postCollectionDescription = "The Turkish cigarette stub from the balcony ashtray is sealed in Evidence."
                    )
                )
            )
        ),
        evidenceCatalog = listOf(
            EvidenceDefinition(
                id = "ev_concert_program",
                code = "EV-01",
                name = "Torn Concert Program",
                category = EvidenceCategory.DOCUMENT,
                summary = "Note on a concert leaflet: '11:42 PM — Don't leave before we settle this.'",
                forensicDetails = "Found on Julian's desk blotter. The blue ink matches Julian's pen, showing he set an 11:42 PM deadline to settle a debt tonight.",
                uvSecretText = "Pen marks pressed from page above: 'M.T. owes $180,000 by midnight.'",
                visualType = ForensicVisualType.CONCERT_PROGRAM,
                foundAtLocationName = "Living Room · Desk",
                linkedSuspectId = "suspect_marcus"
            ),
            EvidenceDefinition(
                id = "ev_vinyl_record",
                code = "EV-02",
                name = "Scratched Chopin Record",
                category = EvidenceCategory.PHYSICAL,
                summary = "Black record with a deep scratch across the grooves from the fight.",
                forensicDetails = "Someone cranked the gramophone loud to drown out shouting at 11:38 PM, then knocked the needle across the record during the struggle.",
                uvSecretText = "Fresh metal cufflink scrape on the wooden cabinet rim.",
                visualType = ForensicVisualType.VINYL_RECORD,
                foundAtLocationName = "Living Room · Gramophone"
            ),
            EvidenceDefinition(
                id = "ev_brass_key",
                code = "EV-03",
                name = "Brass Desk Key",
                category = EvidenceCategory.KEY_ITEM,
                summary = "Small brass key hidden beneath the record player's green felt mat.",
                forensicDetails = "Julian hid his spare desk key inside the record player. Fits the locked bottom drawer of his desk.",
                visualType = ForensicVisualType.BRASS_KEY,
                foundAtLocationName = "Living Room · Gramophone",
                usageHint = "Unlocks the locked desk drawer"
            ),
            EvidenceDefinition(
                id = "ev_provenance_ledger",
                code = "EV-04",
                name = "Red Account Book",
                category = EvidenceCategory.DOCUMENT,
                summary = "Ledger exposing $180,000 in fake painting paperwork tied to Marcus Thorne.",
                forensicDetails = "Three paintings sold by Mercer & Thorne Gallery carry red notes: 'FAKE PROVENANCE — Confront M.T. Oct 14.'",
                uvSecretText = "Paint-thinner and varnish smudges on pages 14–16.",
                visualType = ForensicVisualType.PROVENANCE_LEDGER,
                foundAtLocationName = "Living Room · Desk Drawer",
                linkedSuspectId = "suspect_marcus"
            ),
            EvidenceDefinition(
                id = "ev_crystal_glass",
                code = "EV-05",
                name = "Spiked Wine Glass",
                category = EvidenceCategory.FORENSIC,
                summary = "Broken red wine glass with undissolved sleeping drug grains inside.",
                forensicDetails = "Someone spiked Julian's glass of Merlot to knock him out quietly before going after the study safe.",
                uvSecretText = "Bright blue glow confirms a strong sleeping drug (chloral hydrate).",
                visualType = ForensicVisualType.CRYSTAL_GLASS,
                foundAtLocationName = "Living Room · Rug"
            ),
            EvidenceDefinition(
                id = "ev_shattered_watch",
                code = "EV-06",
                name = "Broken Watch (11:42 PM)",
                category = EvidenceCategory.FORENSIC,
                summary = "Julian's silver watch cracked in the fall, freezing the hands at 11:42 PM.",
                forensicDetails = "Proves the exact minute of the fight—42 minutes after Marcus Thorne claims he left the building.",
                uvSecretText = "Grey herringbone suit wool threads pinched inside the clasp.",
                visualType = ForensicVisualType.SHATTERED_WATCH,
                foundAtLocationName = "Living Room · Side Table",
                linkedSuspectId = "suspect_marcus"
            ),
            EvidenceDefinition(
                id = "ev_telephone_memo",
                code = "EV-07",
                name = "Phone Message Pad",
                category = EvidenceCategory.DOCUMENT,
                summary = "Julian's notes: '11:15 PM — M.T. downstairs' & '11:35 PM — M.T. won't pay.'",
                forensicDetails = "Proves Marcus Thorne arrived at 11:15 PM and refused to pay at 11:35 PM, right before the fight broke out.",
                uvSecretText = "Phone handle was wiped completely clean of fingerprints.",
                visualType = ForensicVisualType.TELEPHONE_MEMO,
                foundAtLocationName = "Living Room · Telephone",
                linkedSuspectId = "suspect_marcus"
            ),
            EvidenceDefinition(
                id = "ev_cleaning_stub",
                code = "EV-08",
                name = "Dry-Cleaning Ticket",
                category = EvidenceCategory.DOCUMENT,
                summary = "Dry-cleaning slip for Elena Vance inside the damp trench coat.",
                forensicDetails = "Explains why Elena's coat is on the rack—she stopped by at 9:30 PM to return sheet music and forgot it.",
                uvSecretText = "Rain spots dried earlier in the night, before the 11:42 PM assault.",
                visualType = ForensicVisualType.CLEANING_STUB,
                foundAtLocationName = "Living Room · Coat Rack",
                linkedSuspectId = "suspect_elena"
            ),
            EvidenceDefinition(
                id = "ev_study_key",
                code = "EV-09",
                name = "Iron Study Key",
                category = EvidenceCategory.KEY_ITEM,
                summary = "Heavy iron key stamped 'STUDY', found inside the locked desk drawer.",
                forensicDetails = "Unlocks the heavy oak study door that locked from inside when the attacker slipped out.",
                visualType = ForensicVisualType.STUDY_KEY,
                foundAtLocationName = "Living Room · Desk Drawer",
                usageHint = "Unlocks the oak study door"
            ),
            EvidenceDefinition(
                id = "ev_police_affidavit",
                code = "EV-10",
                name = "Signed Fraud Statement",
                category = EvidenceCategory.DOCUMENT,
                summary = "Notarized legal statement in the wall safe accusing Marcus Thorne of art fraud.",
                forensicDetails = "Signed Oct 14 and addressed to the District Attorney. Marcus broke into the safe to destroy it before morning.",
                uvSecretText = "Fresh smudge on the wax seal—someone started prying the fold open.",
                visualType = ForensicVisualType.POLICE_AFFIDAVIT,
                foundAtLocationName = "Private Study · Wall Safe",
                linkedSuspectId = "suspect_marcus"
            ),
            EvidenceDefinition(
                id = "ev_boot_footprint",
                code = "EV-11",
                name = "Wet Boot Print",
                category = EvidenceCategory.FORENSIC,
                summary = "Size-10 dress boot prints leading out onto the balcony fire escape.",
                forensicDetails = "Solves the locked room: the culprit slid the hallway door chain from inside, locked the study behind him, and climbed down the fire escape.",
                uvSecretText = "Orange iron rust flakes from the 4th-floor fire ladder.",
                visualType = ForensicVisualType.BOOT_FOOTPRINT,
                foundAtLocationName = "Private Study · Floor",
                linkedSuspectId = "suspect_marcus"
            ),
            EvidenceDefinition(
                id = "ev_uv_photograph",
                code = "EV-12",
                name = "UV Forgery Photo",
                category = EvidenceCategory.FORENSIC,
                summary = "Close-up lab photo showing a fake painter's signature over modern paint.",
                forensicDetails = "Stamped 'Exhibit A — Thorne Gallery Forgery' on the back. Julian had clear scientific proof of Marcus's fraud.",
                uvSecretText = "Batch number matches Thorne Gallery auction #409.",
                visualType = ForensicVisualType.UV_PHOTOGRAPH,
                foundAtLocationName = "Private Study · Work Table",
                linkedSuspectId = "suspect_marcus"
            ),
            EvidenceDefinition(
                id = "ev_turkish_cigarette",
                code = "EV-13",
                name = "Turkish Cigarette Stub",
                category = EvidenceCategory.FORENSIC,
                summary = "Custom gold-tipped Turkish cigarette left in the balcony ashtray.",
                forensicDetails = "Imported blend smoked only by Marcus Thorne—placing him directly on the study balcony after 11:42 PM.",
                uvSecretText = "Fresh clove oil and saliva smoked within the past hour.",
                visualType = ForensicVisualType.TURKISH_CIGARETTE,
                foundAtLocationName = "Private Study · Balcony",
                linkedSuspectId = "suspect_marcus"
            )
        ),
        suspects = listOf(
            SuspectDefinition(
                id = "suspect_elena",
                name = "Elena Vance",
                role = "Violinist · Apt. 4A Neighbor",
                age = 31,
                portraitAssetId = "portrait_elena",
                alibiSummary = "Says she visited around 9:30 PM to return Julian's sheet music, forgot her damp trench coat, heard loud music and a crash around 11:42 PM, and called the building super at 11:50 PM.",
                initiallyAvailable = true,
                traits = listOf(
                    SuspectTraitDefinition(
                        id = "tr_elena_visit",
                        label = "Visited at 9:30 PM",
                        detail = "Returned borrowed sheet music before the storm peaked and left her trench coat on Julian's rack.",
                        requiredEvidenceId = "ev_cleaning_stub"
                    ),
                    SuspectTraitDefinition(
                        id = "tr_elena_witness",
                        label = "Heard Argument at 11:38 PM",
                        detail = "Heard loud Chopin music followed by a crash at 11:42 PM, and saw a man in a grey suit earlier.",
                        requiredFlag = "flag_elena_heard_argument"
                    ),
                    SuspectTraitDefinition(
                        id = "tr_elena_emergency",
                        label = "Called Super at 11:50 PM",
                        detail = "Alerted the building super right after hearing glass break—leading him to cut the chained hallway door.",
                        requiredFlag = "flag_elena_heard_argument"
                    )
                ),
                rootDialogueNodeId = "elena_root",
                dialogueNodes = mapOf(
                    "elena_root" to DialogueNode(
                        id = "elena_root",
                        speakerName = "Elena Vance",
                        moodTag = "Guarded",
                        text = "Detective, I'm glad the super cut that door chain in time. Julian helped sponsor my concerts—I heard shouting next door before midnight, then glass shattering, so I called for help right away.",
                        choices = listOf(
                            DialogueChoice(
                                id = "c_elena_1",
                                label = "Ask what time she visited Julian earlier.",
                                nextNodeId = "elena_earlier"
                            ),
                            DialogueChoice(
                                id = "c_elena_2",
                                label = "Ask what she heard through the wall before calling the super.",
                                nextNodeId = "elena_argument"
                            ),
                            DialogueChoice(
                                id = "c_elena_3",
                                label = "Ask about Julian's gallery partner.",
                                nextNodeId = "elena_marcus",
                                requiredFlag = "flag_elena_heard_argument"
                            )
                        )
                    ),
                    "elena_earlier" to DialogueNode(
                        id = "elena_earlier",
                        speakerName = "Elena Vance",
                        moodTag = "Composed",
                        text = "Around 9:30 PM. Julian seemed anxious—he kept checking his watch and making sure his spare study key was locked away. I rushed out in the rain and forgot my trench coat on his rack.",
                        choices = listOf(
                            DialogueChoice(
                                id = "c_elena_back_1",
                                label = "Ask about the noises around 11:40 PM.",
                                nextNodeId = "elena_argument"
                            )
                        )
                    ),
                    "elena_argument" to DialogueNode(
                        id = "elena_argument",
                        speakerName = "Elena Vance",
                        moodTag = "Tense",
                        text = "At 11:38 PM, the record player suddenly blasted Chopin—like someone wanted to drown out an argument. Four minutes later, a table crashed and glass broke. I called the super at 11:50 PM when everything went dead quiet. Earlier in the hall, I saw a man in a grey suit smoking sweet Turkish cigarettes.",
                        setsFlag = "flag_elena_heard_argument",
                        unlocksJournalEntryId = "jr_elena_testimony",
                        choices = listOf(
                            DialogueChoice(
                                id = "c_elena_to_marcus",
                                label = "Did you know the man in the grey suit?",
                                nextNodeId = "elena_marcus"
                            ),
                            DialogueChoice(
                                id = "c_elena_back_root",
                                label = "Go back.",
                                nextNodeId = "elena_root"
                            )
                        )
                    ),
                    "elena_marcus" to DialogueNode(
                        id = "elena_marcus",
                        speakerName = "Elena Vance",
                        moodTag = "Candid",
                        text = "It was Marcus Thorne, Julian's business partner. Julian told me last week that Marcus was forging painting papers—and that he was going to the District Attorney if Marcus didn't pay him back tonight.",
                        choices = listOf(
                            DialogueChoice(
                                id = "c_elena_done",
                                label = "Thank you, Elena.",
                                nextNodeId = "elena_root"
                            )
                        )
                    )
                ),
                evidenceReactions = mapOf(
                    "ev_cleaning_stub" to EvidenceReaction(
                        responseText = "Yes, that's my dry-cleaning ticket. I hung my damp trench coat on Julian's brass rack at 9:30 and forgot it when I left.",
                        moodTag = "Relieved"
                    ),
                    "ev_vinyl_record" to EvidenceReaction(
                        responseText = "That's the Chopin record! Someone slammed the needle across it around 11:38 PM right before the crash.",
                        moodTag = "Startled",
                        setsFlag = "flag_elena_heard_argument"
                    ),
                    "ev_turkish_cigarette" to EvidenceReaction(
                        responseText = "That's the exact sweet clove smoke I smelled in the hallway! Marcus Thorne always smokes those gold-tipped cigarettes.",
                        moodTag = "Certain"
                    )
                ),
                defaultEvidenceReaction = "I'm sorry, Detective—I didn't see anything like that during my quick visit at 9:30."
            ),
            SuspectDefinition(
                id = "suspect_marcus",
                name = "Marcus Thorne",
                role = "Art Dealer · Mercer & Thorne Gallery",
                age = 42,
                portraitAssetId = "portrait_marcus",
                alibiSummary = "Claims he dropped off paperwork at 10:45 PM, never stepped into the private study, and left in a taxi before 11:00 PM.",
                initiallyAvailable = false,
                unlockRequirement = UnlockRequirement(
                    requiredEvidenceId = "ev_telephone_memo",
                    hintText = "Check the Telephone & Note Pad in the Living Room to learn who 'M.T.' is."
                ),
                traits = listOf(
                    SuspectTraitDefinition(
                        id = "tr_marcus_arrived",
                        label = "Buzzed In at 11:15 PM",
                        detail = "Julian's phone pad disproves his claim that he left before 11:00 PM.",
                        requiredEvidenceId = "ev_telephone_memo"
                    ),
                    SuspectTraitDefinition(
                        id = "tr_marcus_motive",
                        label = "$180,000 Fraud Motive",
                        detail = "Julian's account book and sworn D.A. statement expose Marcus's fake painting sales.",
                        requiredEvidenceId = "ev_police_affidavit"
                    ),
                    SuspectTraitDefinition(
                        id = "tr_marcus_balcony",
                        label = "Was on Study Balcony",
                        detail = "His Turkish cigarette and size-10 boot prints tie him directly to the balcony escape.",
                        requiredEvidenceId = "ev_turkish_cigarette"
                    )
                ),
                rootDialogueNodeId = "marcus_root",
                dialogueNodes = mapOf(
                    "marcus_root" to DialogueNode(
                        id = "marcus_root",
                        speakerName = "Marcus Thorne",
                        moodTag = "Calculating",
                        text = "Make this quick, Detective. Julian and I are business partners. I dropped by before eleven, we talked calmly, and I left him fine. Ask the lobby clerk if you don't believe me.",
                        choices = listOf(
                            DialogueChoice(
                                id = "c_marcus_1",
                                label = "Julian's pad says you arrived at 11:15 PM.",
                                nextNodeId = "marcus_time",
                                requiredEvidenceId = "ev_telephone_memo"
                            ),
                            DialogueChoice(
                                id = "c_marcus_2",
                                label = "Did you go into Julian's private study?",
                                nextNodeId = "marcus_study"
                            ),
                            DialogueChoice(
                                id = "c_marcus_3",
                                label = "Ask about the $180,000 missing from the gallery books.",
                                nextNodeId = "marcus_forgeries",
                                requiredEvidenceId = "ev_provenance_ledger"
                            )
                        )
                    ),
                    "marcus_time" to DialogueNode(
                        id = "marcus_time",
                        speakerName = "Marcus Thorne",
                        moodTag = "Defensive",
                        text = "Julian must have written the time wrong! Even if I arrived at 11:15, I only stayed five minutes. I was nowhere near that apartment by 11:30.",
                        choices = listOf(
                            DialogueChoice(
                                id = "c_marcus_back_1",
                                label = "Go back.",
                                nextNodeId = "marcus_root"
                            )
                        )
                    ),
                    "marcus_study" to DialogueNode(
                        id = "marcus_study",
                        speakerName = "Marcus Thorne",
                        moodTag = "Cool",
                        text = "Julian always kept that oak study locked tight. I never stepped onto his balcony, and I certainly didn't climb down a wet fire escape in a tailored suit.",
                        choices = listOf(
                            DialogueChoice(
                                id = "c_marcus_back_2",
                                label = "Go back.",
                                nextNodeId = "marcus_root"
                            )
                        )
                    ),
                    "marcus_forgeries" to DialogueNode(
                        id = "marcus_forgeries",
                        speakerName = "Marcus Thorne",
                        moodTag = "Hostile",
                        text = "Watch your tone, Detective. Accounting disputes aren't a crime. Unless you have proof putting me inside that locked room at 11:42 PM, we're done talking.",
                        choices = listOf(
                            DialogueChoice(
                                id = "c_marcus_back_3",
                                label = "Go back.",
                                nextNodeId = "marcus_root"
                            )
                        )
                    )
                ),
                evidenceReactions = mapOf(
                    "ev_shattered_watch" to EvidenceReaction(
                        responseText = "11:42 PM?! That watch could have broken anytime! Grey suit fibers don't prove it was me—lots of men wear grey wool!",
                        moodTag = "Rattled",
                        setsFlag = "flag_marcus_watch_confronted",
                        unlocksJournalEntryId = "jr_alibi_cracking"
                    ),
                    "ev_turkish_cigarette" to EvidenceReaction(
                        responseText = "Wait—no, I tossed that—Julian must have kept a spare pack of my cigarettes! You can't prove I was out on that balcony!",
                        moodTag = "Cornered",
                        setsFlag = "flag_marcus_smoke_confronted",
                        breaksAlibi = true,
                        unlocksJournalEntryId = "jr_alibi_shattered"
                    ),
                    "ev_police_affidavit" to EvidenceReaction(
                        responseText = "How did you open that safe?! He swore he wouldn't hand that paper to the District Attorney until morning! If that gets out, I'm finished—",
                        moodTag = "Panicked",
                        setsFlag = "flag_marcus_affidavit_confronted",
                        breaksAlibi = true,
                        unlocksJournalEntryId = "jr_alibi_shattered"
                    ),
                    "ev_crystal_glass" to EvidenceReaction(
                        responseText = "Sleeping medicine? I don't even drink red wine. Why would I drug my own business partner?",
                        moodTag = "Evasive"
                    )
                ),
                defaultEvidenceReaction = "That proves nothing about me, Detective. Show me real proof."
            )
        ),
        journalEntries = listOf(
            JournalEntryDefinition(
                id = "jr_case_opened",
                timestampLabel = "12:05 AM",
                title = "Break-In at Apartment 4B",
                body = "Neighbor Elena Vance heard shouting and breaking glass at 11:42 PM and called the building super at 11:50 PM. The super cut the chained hallway door to let you in while paramedics head upstairs. Search the room to learn who attacked Julian Mercer and how they escaped.",
                categoryTag = "CASE BRIEF"
            ),
            JournalEntryDefinition(
                id = "jr_victim_examined",
                timestampLabel = "VICTIM",
                title = "Julian Mercer Examined",
                body = "Julian is unconscious but breathing steadily while paramedics arrive. A bruised jaw, wine-stained torn cuff, and grey suit fibers under UV light show he fought his attacker before falling.",
                categoryTag = "VICTIM"
            ),
            JournalEntryDefinition(
                id = "jr_desk_meeting",
                timestampLabel = "DESK",
                title = "11:42 PM Settlement Deadline",
                body = "A torn concert program on the desk says: '11:42 PM — Don't leave before we settle this.' UV light revealed pressed writing: 'M.T. owes $180,000 by midnight.'",
                categoryTag = "LEAD"
            ),
            JournalEntryDefinition(
                id = "jr_brass_key",
                timestampLabel = "GRAMOPHONE",
                title = "Brass Key Under Record",
                body = "Under the scratched Chopin record was a small brass key. Try using it on the locked desk drawer.",
                categoryTag = "ITEM"
            ),
            JournalEntryDefinition(
                id = "jr_ledger_forgeries",
                timestampLabel = "DRAWER",
                title = "$180,000 Art Forgery",
                body = "Inside the desk drawer, a red account book exposes $180,000 in fake paintings tied to 'M.T.' You also found the Iron Study Key.",
                categoryTag = "MOTIVE"
            ),
            JournalEntryDefinition(
                id = "jr_sedative_wine",
                timestampLabel = "WINE",
                title = "Drugged Merlot",
                body = "The broken wine glass holds sleeping drug grains that glow bright blue under UV light. The attacker first tried to knock Julian out quietly.",
                categoryTag = "CLUE"
            ),
            JournalEntryDefinition(
                id = "jr_time_of_struggle",
                timestampLabel = "11:42 PM",
                title = "Struggle Frozen at 11:42 PM",
                body = "Julian's broken watch stopped at 11:42 PM with grey wool suit fibers pinched in the clasp—pinpointing the exact minute of the fight.",
                categoryTag = "TIMELINE"
            ),
            JournalEntryDefinition(
                id = "jr_marcus_summoned",
                timestampLabel = "PHONE",
                title = "Marcus Thorne Arrived at 11:15 PM",
                body = "Julian's pad shows 'M.T.' (Marcus Thorne) arrived at 11:15 PM and refused to pay at 11:35 PM. Under UV light, the phone handle was wiped clean of prints. You can now question Marcus Thorne.",
                categoryTag = "SUSPECT"
            ),
            JournalEntryDefinition(
                id = "jr_elena_coat",
                timestampLabel = "COAT RACK",
                title = "Elena's Trench Coat",
                body = "A dry-cleaning ticket shows neighbor Elena Vance left her damp trench coat on the rack during an earlier 9:30 PM visit. The grey fedora on top is Julian's.",
                categoryTag = "ALIBI"
            ),
            JournalEntryDefinition(
                id = "jr_safe_hint",
                timestampLabel = "PORTRAIT",
                title = "Safe Code Hint",
                body = "Behind the crooked portrait, Julian penciled: 'Safe = Settlement Time (11:42).' Fresh smudges show the attacker checked behind this frame too.",
                categoryTag = "PUZZLE"
            ),
            JournalEntryDefinition(
                id = "jr_study_unlocked",
                timestampLabel = "STUDY",
                title = "Private Study Opened",
                body = "Used Julian's spare Iron Study Key to open the oak door that locked from inside. Step into the Private Study & Balcony to keep searching.",
                categoryTag = "ROOM"
            ),
            JournalEntryDefinition(
                id = "jr_affidavit_found",
                timestampLabel = "SAFE",
                title = "Sworn Fraud Statement",
                body = "Opened the wall safe with 1142. Inside was Julian's signed legal statement accusing Marcus Thorne of art fraud—ready for the District Attorney in the morning.",
                categoryTag = "MOTIVE"
            ),
            JournalEntryDefinition(
                id = "jr_balcony_escape",
                timestampLabel = "BALCONY",
                title = "Locked-Room Mystery Solved",
                body = "Size-10 wet boot prints with fire-escape rust lead out onto the balcony. The attacker slid the hallway chain from inside, locked the study door behind him, and climbed down the fire escape.",
                categoryTag = "ESCAPE"
            ),
            JournalEntryDefinition(
                id = "jr_uv_proof",
                timestampLabel = "LAB",
                title = "UV Photo of Fake Signature",
                body = "On the work table, Julian's UV photo proves a fake painter's signature was painted over modern primer at Thorne Gallery.",
                categoryTag = "PROOF"
            ),
            JournalEntryDefinition(
                id = "jr_turkish_smoke",
                timestampLabel = "ASHTRAY",
                title = "Turkish Cigarette on Balcony",
                body = "A freshly smoked gold-tipped Turkish cigarette sits in the balcony ashtray—Marcus Thorne's personal brand.",
                categoryTag = "PROOF"
            ),
            JournalEntryDefinition(
                id = "jr_elena_testimony",
                timestampLabel = "WITNESS",
                title = "Elena Heard Fight & Called Super",
                body = "Elena Vance heard loud Chopin music at 11:38 PM, a crash at 11:42 PM, and called the super at 11:50 PM. Earlier she saw Marcus Thorne in a grey suit smelling of Turkish smoke.",
                categoryTag = "WITNESS"
            ),
            JournalEntryDefinition(
                id = "jr_alibi_cracking",
                timestampLabel = "INTERVIEW",
                title = "Marcus's Story Shaken",
                body = "Showing Marcus the 11:42 PM broken watch visibly shook his claim that he left before 11:00 PM.",
                categoryTag = "SUSPECT"
            ),
            JournalEntryDefinition(
                id = "jr_alibi_shattered",
                timestampLabel = "CAUGHT",
                title = "Marcus Caught in a Lie",
                body = "Confronted with study evidence, Marcus panicked—proving he was on the balcony after 11:42 PM trying to destroy the fraud statement. Open Solve Case to accuse him!",
                categoryTag = "SOLVED"
            )
        ),
        deductionPuzzle = DeductionPuzzleDefinition(
            prompt = "Connect the clues to name who attacked Julian, why, and the key proof.",
            minEvidenceRequired = 8,
            culpritOptions = listOf(
                DeductionOption("suspect_marcus", "Marcus Thorne", "Business partner · Gallery dealer"),
                DeductionOption("suspect_elena", "Elena Vance", "Neighbor · Apt. 4A Violinist"),
                DeductionOption("unknown_burglar", "Random Burglar", "Stranger climbing the fire escape")
            ),
            motiveOptions = listOf(
                DeductionOption(
                    "motive_forgery",
                    "Hide $180k Art Fraud Statement",
                    "Stop Julian from giving signed forgery proof to the District Attorney"
                ),
                DeductionOption(
                    "motive_music",
                    "Steal Rare Chopin Sheet Music",
                    "Take a borrowed music book before morning"
                ),
                DeductionOption(
                    "motive_robbery",
                    "Petty Cash Robbery",
                    "Grab loose cash and valuables from the desk"
                )
            ),
            keyEvidenceOptions = listOf(
                DeductionOption(
                    "ev_turkish_cigarette",
                    "Turkish Cigarette & Safe Statement",
                    "Places Marcus on the balcony after 11:42 PM beside his motive"
                ),
                DeductionOption(
                    "ev_cleaning_stub",
                    "Elena's Dry-Cleaning Ticket",
                    "Receipt left in the coat from her 9:30 PM visit"
                ),
                DeductionOption(
                    "ev_vinyl_record",
                    "Scratched Chopin Record",
                    "Damaged shellac disc found on the record player"
                )
            ),
            correctCulpritId = "suspect_marcus",
            correctMotiveId = "motive_forgery",
            correctKeyEvidenceId = "ev_turkish_cigarette",
            closingNarrative = "CASE CLOSED — Marcus Thorne arrived at 11:15 PM, slipped sleeping medicine into Julian's wine, and refused to repay the $180,000 at 11:35 PM. When Julian reached for the phone, Marcus cranked the Chopin record at 11:38 PM, wiped the handset, and knocked Julian out at 11:42 PM—cracking his watch. To fake a locked room, Marcus chained the hallway door from inside, slipped through the self-locking study door, opened the safe (1142) to grab the D.A. statement, smoked a Turkish cigarette on the balcony, and climbed down the fire escape just minutes before Elena Vance called the super at 11:50 PM."
        )
    )
}

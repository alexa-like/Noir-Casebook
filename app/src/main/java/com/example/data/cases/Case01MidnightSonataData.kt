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
        caseNumber = "CASE FILE #01",
        title = "Nocturne in Apartment 4B",
        subtitle = "Locked-Room Assault & Forgery Syndicate",
        synopsis = "Art financier Julian Mercer was found unconscious inside his bolted fourth-floor apartment at 11:42 PM during a relentless storm. Uncover how the intruder entered, expose a $180,000 gallery forgery ring, and break the culprit's alibi.",
        victimName = "Julian Mercer",
        victimBio = "48 · Rare manuscript collector & fine-art financier. Known for meticulous record-keeping and a bitter recent rift with his gallery partner.",
        incidentTime = "23:42 · October 14",
        startingLocationId = "loc_living_room",
        locations = listOf(
            LocationDefinition(
                id = "loc_living_room",
                name = "Apt. 4B — Main Living Room",
                shortLabel = "Living Room",
                zoneLabel = "Main Suite",
                description = "A rain-lashed salon lit by a green banker's lamp. Signs of a sudden struggle surround the crimson rug, while an oak door seals off the private study.",
                sceneAssetId = "scene_apartment_main",
                ambientMood = AmbientMood.RAINY_LAMPLIGHT,
                initiallyUnlocked = true,
                mapCoordinates = NormalizedPoint(0.32f, 0.56f),
                hotspots = listOf(
                    HotspotDefinition(
                        id = "hs_desk_blotter",
                        title = "Mahogany Desk Blotter",
                        category = HotspotCategory.OBJECT,
                        normalizedBounds = NormalizedRect(0.02f, 0.48f, 0.26f, 0.69f),
                        anchorPoint = NormalizedPoint(0.14f, 0.57f),
                        overlayStyle = HotspotOverlayStyle.BRASS_PULSE,
                        forensicVisualType = ForensicVisualType.CONCERT_PROGRAM,
                        initialDescription = "Julian's heavy mahogany desk. Under the emerald lamp, a torn symphony program sits beside an uncapped fountain pen.",
                        inspectionDetail = "You lift the torn concert program from the leather blotter. Handwritten ink across the margin reads: '23:42 — Don't leave before final settlement.'",
                        uvRevealNote = "UV sweep reveals pressed indentation marks from a second sheet: 'M.T. owes $180,000 by midnight.'",
                        grantsEvidenceIds = listOf("ev_concert_program"),
                        unlocksJournalEntryIds = listOf("jr_desk_meeting"),
                        postCollectionDescription = "The desk blotter has been logged. The lower middle drawer remains bolted shut."
                    ),
                    HotspotDefinition(
                        id = "hs_desk_drawer",
                        title = "Locked Desk Drawer",
                        category = HotspotCategory.LOCKED_CONTAINER,
                        normalizedBounds = NormalizedRect(0.02f, 0.70f, 0.25f, 0.92f),
                        anchorPoint = NormalizedPoint(0.13f, 0.80f),
                        overlayStyle = HotspotOverlayStyle.LOCK_GLYPH,
                        forensicVisualType = ForensicVisualType.PROVENANCE_LEDGER,
                        initialDescription = "The deep mahogany drawer is fitted with a solid brass mortise lock. Fresh scratch marks surround the keyhole.",
                        inspectionDetail = "Turning the brass key releases the mortise latch. Inside rests a red leather valuation ledger alongside a heavy iron passkey stamped 'STUDY'.",
                        uvRevealNote = "UV inspection of the ledger spine shows faint turpentine smudges—typical of an art restoration studio.",
                        requiredEvidenceId = "ev_brass_key",
                        lockedHint = "Locked with a small brass warded lock. Search the salon for a matching brass key.",
                        grantsEvidenceIds = listOf("ev_provenance_ledger", "ev_study_key"),
                        unlocksJournalEntryIds = listOf("jr_ledger_forgeries"),
                        postCollectionDescription = "The unlocked desk drawer yielded the Forged Provenance Ledger and the Iron Study Key."
                    ),
                    HotspotDefinition(
                        id = "hs_gramophone",
                        title = "Brass Gramophone",
                        category = HotspotCategory.OBJECT,
                        normalizedBounds = NormalizedRect(0.24f, 0.36f, 0.40f, 0.60f),
                        anchorPoint = NormalizedPoint(0.32f, 0.48f),
                        overlayStyle = HotspotOverlayStyle.BRASS_PULSE,
                        forensicVisualType = ForensicVisualType.VINYL_RECORD,
                        initialDescription = "A vintage brass-horn phonograph. The tonearm rests awkwardly near the outer rim of a black shellac record.",
                        inspectionDetail = "Lifting the scratched Chopin nocturne record exposes a glint of metal tucked beneath the green felt platter mat—an ornate brass desk key.",
                        uvRevealNote = "UV light highlights a fresh silver cufflink scrape along the mahogany cabinet edge.",
                        grantsEvidenceIds = listOf("ev_vinyl_record", "ev_brass_key"),
                        unlocksJournalEntryIds = listOf("jr_brass_key"),
                        postCollectionDescription = "The phonograph turntable has been searched; both the scratched disc and brass key are bagged."
                    ),
                    HotspotDefinition(
                        id = "hs_wine_glass",
                        title = "Shattered Wine Glass",
                        category = HotspotCategory.FORENSIC_TRACE,
                        normalizedBounds = NormalizedRect(0.39f, 0.66f, 0.56f, 0.86f),
                        anchorPoint = NormalizedPoint(0.47f, 0.75f),
                        overlayStyle = HotspotOverlayStyle.FORENSIC_TRACE,
                        forensicVisualType = ForensicVisualType.CRYSTAL_GLASS,
                        initialDescription = "A stemmed crystal goblet lies on its side in a dark Merlot stain across the crimson Persian rug.",
                        inspectionDetail = "You collect the glass using forceps. Undissolved white crystalline grains cling inside the bowl—this wasn't merely spilled wine.",
                        uvRevealNote = "UV fluorescence confirms chloral hydrate sedative crystals mixed into the Merlot dregs.",
                        grantsEvidenceIds = listOf("ev_crystal_glass"),
                        unlocksJournalEntryIds = listOf("jr_sedative_wine"),
                        postCollectionDescription = "Forensic swabs and the sedative-laced crystal glass are secured in Evidence."
                    ),
                    HotspotDefinition(
                        id = "hs_telephone",
                        title = "Rotary Telephone & Pad",
                        category = HotspotCategory.OBJECT,
                        normalizedBounds = NormalizedRect(0.49f, 0.43f, 0.58f, 0.54f),
                        anchorPoint = NormalizedPoint(0.535f, 0.48f),
                        overlayStyle = HotspotOverlayStyle.BRASS_PULSE,
                        forensicVisualType = ForensicVisualType.TELEPHONE_MEMO,
                        initialDescription = "A black Bakelite rotary phone on the corner stand, next to a spiral message pad.",
                        inspectionDetail = "Julian logged two evening calls: '11:15 PM — M.T. downstairs, buzz him up' and '11:50 PM — Miss Vance phoned Super after hearing crash.'",
                        uvRevealNote = "UV light shows no fingerprints on the receiver—someone wiped the Bakelite handset clean.",
                        grantsEvidenceIds = listOf("ev_telephone_memo"),
                        unlocksSuspectIds = listOf("suspect_marcus"),
                        unlocksJournalEntryIds = listOf("jr_marcus_summoned"),
                        postCollectionDescription = "The memo pad has been logged, identifying Marcus Thorne ('M.T.') as the 11:15 PM visitor."
                    ),
                    HotspotDefinition(
                        id = "hs_side_table",
                        title = "Overturned Side Table",
                        category = HotspotCategory.FORENSIC_TRACE,
                        normalizedBounds = NormalizedRect(0.57f, 0.58f, 0.72f, 0.82f),
                        anchorPoint = NormalizedPoint(0.64f, 0.70f),
                        overlayStyle = HotspotOverlayStyle.FORENSIC_TRACE,
                        forensicVisualType = ForensicVisualType.SHATTERED_WATCH,
                        initialDescription = "A mahogany side table knocked onto its side beside the leather armchair, silver tray scattered on the floor.",
                        inspectionDetail = "Wedged beneath the table leg is Julian's silver pocket wristwatch. Its crystal cracked on impact, freezing the hands at exactly 11:42 PM.",
                        uvRevealNote = "UV reveals microscopic flecks of grey wool suit fabric caught in the broken watch clasp.",
                        grantsEvidenceIds = listOf("ev_shattered_watch"),
                        unlocksJournalEntryIds = listOf("jr_time_of_struggle"),
                        postCollectionDescription = "The shattered wristwatch (stopped at 11:42 PM) is safely logged in Evidence."
                    ),
                    HotspotDefinition(
                        id = "hs_coat_rack",
                        title = "Brass Coat Rack",
                        category = HotspotCategory.OBJECT,
                        normalizedBounds = NormalizedRect(0.72f, 0.33f, 0.82f, 0.74f),
                        anchorPoint = NormalizedPoint(0.765f, 0.48f),
                        overlayStyle = HotspotOverlayStyle.BRASS_PULSE,
                        forensicVisualType = ForensicVisualType.CLEANING_STUB,
                        initialDescription = "A tall brass stand holding a damp charcoal trench coat and fedora—the shoulders are still wet from tonight's rain.",
                        inspectionDetail = "Inside the trench coat pocket you find a dry-cleaning receipt from 'Vance Conservatory Cleaners', proving Elena Vance visited earlier this evening.",
                        uvRevealNote = "UV confirms rainwater saturation less than two hours old—the coat belongs to someone who walked through the storm.",
                        grantsEvidenceIds = listOf("ev_cleaning_stub"),
                        unlocksJournalEntryIds = listOf("jr_elena_coat"),
                        postCollectionDescription = "The conservatory receipt from the coat pocket has been collected."
                    ),
                    HotspotDefinition(
                        id = "hs_crooked_portrait",
                        title = "Crooked Oil Portrait",
                        category = HotspotCategory.OBJECT,
                        normalizedBounds = NormalizedRect(0.75f, 0.11f, 0.86f, 0.32f),
                        anchorPoint = NormalizedPoint(0.805f, 0.21f),
                        overlayStyle = HotspotOverlayStyle.BRASS_PULSE,
                        forensicVisualType = ForensicVisualType.CROOKED_PORTRAIT,
                        initialDescription = "A framed oil portrait hangs noticeably askew above the coat rack, as though jarred during a scuffle.",
                        inspectionDetail = "Peering behind the tilted gilt frame, you spot a faint pencil reminder written on the wallpaper: 'Safe = Watch Time.'",
                        uvRevealNote = "UV highlights dusty finger marks along the bottom frame edge—someone checked behind this painting tonight.",
                        unlocksJournalEntryIds = listOf("jr_safe_hint"),
                        setsFlag = "flag_found_safe_hint",
                        postCollectionDescription = "The pencil note behind the portrait reads: 'Safe = Watch Time.'"
                    ),
                    HotspotDefinition(
                        id = "hs_study_door",
                        title = "Oak Study Door",
                        category = HotspotCategory.DOORWAY,
                        normalizedBounds = NormalizedRect(0.87f, 0.22f, 0.99f, 0.86f),
                        anchorPoint = NormalizedPoint(0.92f, 0.54f),
                        overlayStyle = HotspotOverlayStyle.DOOR_ARROW,
                        forensicVisualType = ForensicVisualType.OAK_DOOR,
                        initialDescription = "A heavy paneled oak door leading into Julian's private study and balcony.",
                        inspectionDetail = "You slide the Iron Study Key into the deadbolt. With a heavy metallic click, the door swings inward toward the rain-chilled study.",
                        uvRevealNote = "UV traces smudged damp glove marks around the brass doorknob.",
                        requiredEvidenceId = "ev_study_key",
                        lockedHint = "Bolted from the outside with an iron mortise lock. Check Julian's locked desk drawer for the Study Key.",
                        unlocksLocationId = "loc_study_balcony",
                        unlocksJournalEntryIds = listOf("jr_study_unlocked"),
                        postCollectionDescription = "The Oak Study Door is unlocked. You can step into the Private Study & Balcony."
                    )
                )
            ),
            LocationDefinition(
                id = "loc_study_balcony",
                name = "Apt. 4B — Private Study & Balcony",
                shortLabel = "Private Study",
                zoneLabel = "East Wing",
                description = "Bookshelves line a shadowy alcove where French doors stand ajar to the storm. Muddy tracks lead straight from the iron balcony toward a concealed steel safe.",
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
                        title = "Concealed Steel Safe",
                        category = HotspotCategory.SAFE_KEYPAD,
                        normalizedBounds = NormalizedRect(0.18f, 0.22f, 0.32f, 0.58f),
                        anchorPoint = NormalizedPoint(0.25f, 0.40f),
                        overlayStyle = HotspotOverlayStyle.LOCK_GLYPH,
                        forensicVisualType = ForensicVisualType.WALL_SAFE,
                        initialDescription = "Hidden behind a swung-open portrait sits a heavy steel wall safe with a 4-digit mechanical dial.",
                        inspectionDetail = "Entering 1-1-4-2 releases the steel bolts! Inside lies a signed, notarized affidavit naming Marcus Thorne in three art forgery schemes—ready for the District Attorney.",
                        uvRevealNote = "UV powder clings to keys 1, 2, and 4 on the dial plate, confirming recent tampering.",
                        safeCode = "1142",
                        lockedHint = "Requires a 4-digit combination. Remember the note behind the crooked portrait: 'Safe = Watch Time.'",
                        grantsEvidenceIds = listOf("ev_police_affidavit"),
                        unlocksJournalEntryIds = listOf("jr_affidavit_found"),
                        postCollectionDescription = "The steel safe stands open; the Police Fraud Affidavit is now in your Evidence Locker."
                    ),
                    HotspotDefinition(
                        id = "hs_footprints",
                        title = "Wet Boot Footprints",
                        category = HotspotCategory.FORENSIC_TRACE,
                        normalizedBounds = NormalizedRect(0.35f, 0.66f, 0.61f, 0.95f),
                        anchorPoint = NormalizedPoint(0.48f, 0.80f),
                        overlayStyle = HotspotOverlayStyle.FORENSIC_TRACE,
                        forensicVisualType = ForensicVisualType.BOOT_FOOTPRINT,
                        initialDescription = "Damp, grit-laden footprints trail across the parquet floor from the open balcony door toward the wall safe.",
                        inspectionDetail = "You photograph and measure the prints: Men's Size 10 dress-boot with a worn right heel and orange iron-oxide rust flakes from the exterior fire escape.",
                        uvRevealNote = "UV highlights trace limestone dust from the alley pavement beneath the balcony.",
                        grantsEvidenceIds = listOf("ev_boot_footprint"),
                        unlocksJournalEntryIds = listOf("jr_balcony_escape"),
                        postCollectionDescription = "Size-10 boot impressions documented. The intruder fled via the balcony fire escape—explaining the locked front door."
                    ),
                    HotspotDefinition(
                        id = "hs_drafting_table",
                        title = "Drafting Desk & Camera",
                        category = HotspotCategory.OBJECT,
                        normalizedBounds = NormalizedRect(0.58f, 0.44f, 0.78f, 0.66f),
                        anchorPoint = NormalizedPoint(0.68f, 0.54f),
                        overlayStyle = HotspotOverlayStyle.BRASS_PULSE,
                        forensicVisualType = ForensicVisualType.UV_PHOTOGRAPH,
                        initialDescription = "Julian's inspection bench holds a 35mm rangefinder camera, brass loupe, and scattered darkroom prints.",
                        inspectionDetail = "Pinned under the loupe is a high-contrast UV macro photograph showing a forged 19th-century signature layered over modern zinc-white primer.",
                        uvRevealNote = "UV reveals Julian's handwritten stamp on the back: 'Exhibit A — Thorne Gallery Forgery.'",
                        grantsEvidenceIds = listOf("ev_uv_photograph"),
                        unlocksJournalEntryIds = listOf("jr_uv_proof"),
                        postCollectionDescription = "Julian's Macro UV Forgery Photograph has been bagged as hard proof."
                    ),
                    HotspotDefinition(
                        id = "hs_balcony_ashtray",
                        title = "Balcony Railing & Ashtray",
                        category = HotspotCategory.FORENSIC_TRACE,
                        normalizedBounds = NormalizedRect(0.65f, 0.58f, 0.86f, 0.92f),
                        anchorPoint = NormalizedPoint(0.75f, 0.72f),
                        overlayStyle = HotspotOverlayStyle.FORENSIC_TRACE,
                        forensicVisualType = ForensicVisualType.TURKISH_CIGARETTE,
                        initialDescription = "Beside the rain-soaked iron railing sits a brass ashtray with a half-smoked cigarette and an amber whiskey tumbler.",
                        inspectionDetail = "The gold-tipped filter bears custom monogrammed paper: imported Turkish blend cigarettes, extinguished hastily in the rain.",
                        uvRevealNote = "UV detects traces of clove oil and fresh saliva—smoked within the last hour on the balcony.",
                        grantsEvidenceIds = listOf("ev_turkish_cigarette"),
                        unlocksJournalEntryIds = listOf("jr_turkish_smoke"),
                        postCollectionDescription = "The custom Turkish cigarette butt from the balcony ashtray is sealed in Evidence."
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
                summary = "Handwritten note on a symphony program: '23:42 — Don't leave before settlement.'",
                forensicDetails = "Found on the mahogany desk blotter. The fountain-pen ink matches Julian Mercer's desk pen, confirming he scheduled a tense late-night confrontation.",
                uvSecretText = "Impression indentation from page above: 'M.T. owes $180,000 by midnight.'",
                visualType = ForensicVisualType.CONCERT_PROGRAM,
                foundAtLocationName = "Main Living Room · Desk",
                linkedSuspectId = "suspect_marcus"
            ),
            EvidenceDefinition(
                id = "ev_vinyl_record",
                code = "EV-02",
                name = "Scratched Nocturne Disc",
                category = EvidenceCategory.PHYSICAL,
                summary = "Chopin shellac record gouged violently mid-track during the altercation.",
                forensicDetails = "The gramophone tonearm was knocked diagonally across Groove 4, likely to drown out raised voices before the struggle turned physical.",
                uvSecretText = "Silver cufflink scrape mark on the mahogany rim.",
                visualType = ForensicVisualType.VINYL_RECORD,
                foundAtLocationName = "Main Living Room · Gramophone"
            ),
            EvidenceDefinition(
                id = "ev_brass_key",
                code = "EV-03",
                name = "Ornate Brass Desk Key",
                category = EvidenceCategory.KEY_ITEM,
                summary = "Small warded brass key hidden beneath the gramophone's green felt platter.",
                forensicDetails = "Julian concealed his desk key inside the phonograph cabinet. Fits the locked lower drawer of his mahogany writing desk.",
                visualType = ForensicVisualType.BRASS_KEY,
                foundAtLocationName = "Main Living Room · Gramophone"
            ),
            EvidenceDefinition(
                id = "ev_provenance_ledger",
                code = "EV-04",
                name = "Forged Provenance Ledger",
                category = EvidenceCategory.DOCUMENT,
                summary = "Accounting book exposing $180,000 in falsified gallery certificates tied to Marcus Thorne.",
                forensicDetails = "Three oil paintings brokered by Thorne Gallery carry red-ink annotations: 'FAKE PROVENANCE — Confront M.T. Oct 14.'",
                uvSecretText = "Turpentine & restoration varnish smears on pages 14–16.",
                visualType = ForensicVisualType.PROVENANCE_LEDGER,
                foundAtLocationName = "Main Living Room · Desk Drawer",
                linkedSuspectId = "suspect_marcus"
            ),
            EvidenceDefinition(
                id = "ev_crystal_glass",
                code = "EV-05",
                name = "Sedative-Laced Crystal Glass",
                category = EvidenceCategory.FORENSIC,
                summary = "Shattered Merlot glass containing undissolved chloral hydrate sedative crystals.",
                forensicDetails = "Someone spiked Julian's nightcap to incapacitate him quietly before accessing the study safe.",
                uvSecretText = "Bright cyan UV fluorescence confirms chloral hydrate residue.",
                visualType = ForensicVisualType.CRYSTAL_GLASS,
                foundAtLocationName = "Main Living Room · Crimson Rug"
            ),
            EvidenceDefinition(
                id = "ev_shattered_watch",
                code = "EV-06",
                name = "Shattered Wristwatch (11:42)",
                category = EvidenceCategory.FORENSIC,
                summary = "Julian's silver watch cracked during the fall, locking its hands at 11:42 PM.",
                forensicDetails = "Establishes the exact minute of the physical struggle—42 minutes after Marcus Thorne claims he left the building.",
                uvSecretText = "Grey herringbone wool fibers pinched inside the broken clasp.",
                visualType = ForensicVisualType.SHATTERED_WATCH,
                foundAtLocationName = "Main Living Room · Side Table",
                linkedSuspectId = "suspect_marcus"
            ),
            EvidenceDefinition(
                id = "ev_telephone_memo",
                code = "EV-07",
                name = "Telephone Memo Pad",
                category = EvidenceCategory.DOCUMENT,
                summary = "Call log: '11:15 PM — M.T. downstairs' & '11:50 PM — Miss Vance called Super.'",
                forensicDetails = "Proves Marcus Thorne arrived at 11:15 PM and Elena Vance alerted the building superintendent immediately after hearing the crash.",
                uvSecretText = "Bakelite receiver was wiped clean of prints.",
                visualType = ForensicVisualType.TELEPHONE_MEMO,
                foundAtLocationName = "Main Living Room · Telephone",
                linkedSuspectId = "suspect_marcus"
            ),
            EvidenceDefinition(
                id = "ev_cleaning_stub",
                code = "EV-08",
                name = "Conservatory Cleaning Stub",
                category = EvidenceCategory.DOCUMENT,
                summary = "Dry-cleaning receipt belonging to Elena Vance inside the damp foyer coat.",
                forensicDetails = "Explains why Elena's spare coat was hanging in Julian's entryway—she came over earlier to return borrowed sheet music.",
                uvSecretText = "Rainwater saturation matches 9:30 PM downpour, prior to the assault.",
                visualType = ForensicVisualType.CLEANING_STUB,
                foundAtLocationName = "Main Living Room · Coat Rack",
                linkedSuspectId = "suspect_elena"
            ),
            EvidenceDefinition(
                id = "ev_study_key",
                code = "EV-09",
                name = "Iron Study Passkey",
                category = EvidenceCategory.KEY_ITEM,
                summary = "Heavy iron mortise key stamped 'STUDY', recovered from the locked desk drawer.",
                forensicDetails = "Unlocks the bolted oak door separating the Main Living Room from Julian's Private Study & Balcony.",
                visualType = ForensicVisualType.STUDY_KEY,
                foundAtLocationName = "Main Living Room · Desk Drawer"
            ),
            EvidenceDefinition(
                id = "ev_police_affidavit",
                code = "EV-10",
                name = "Signed Police Fraud Affidavit",
                category = EvidenceCategory.DOCUMENT,
                summary = "Sworn statement inside the wall safe accusing Marcus Thorne of criminal art fraud.",
                forensicDetails = "Notarized Oct 14 and addressed to the District Attorney. Marcus broke into the safe to destroy this document before morning.",
                uvSecretText = "Fresh smudge on wax seal—someone started prying the envelope open.",
                visualType = ForensicVisualType.POLICE_AFFIDAVIT,
                foundAtLocationName = "Private Study · Wall Safe",
                linkedSuspectId = "suspect_marcus"
            ),
            EvidenceDefinition(
                id = "ev_boot_footprint",
                code = "EV-11",
                name = "Size-10 Boot Impression",
                category = EvidenceCategory.FORENSIC,
                summary = "Muddy cobbled-heel dress boot prints leading out onto the balcony fire escape.",
                forensicDetails = "Solves the 'locked-room' puzzle: the culprit bolted the hallway door from inside and descended the iron fire escape.",
                uvSecretText = "Contains iron-oxide rust flakes from the 4th-floor fire ladder.",
                visualType = ForensicVisualType.BOOT_FOOTPRINT,
                foundAtLocationName = "Private Study · Parquet Floor",
                linkedSuspectId = "suspect_marcus"
            ),
            EvidenceDefinition(
                id = "ev_uv_photograph",
                code = "EV-12",
                name = "Macro UV Forgery Photo",
                category = EvidenceCategory.FORENSIC,
                summary = "Julian's lab photograph proving a forged signature over modern zinc primer.",
                forensicDetails = "Backstamped 'Exhibit A — Thorne Gallery'. Confirms Julian possessed undeniable scientific proof of Marcus's fraud.",
                uvSecretText = "Batch serial matches Thorne Gallery auction #409.",
                visualType = ForensicVisualType.UV_PHOTOGRAPH,
                foundAtLocationName = "Private Study · Drafting Desk",
                linkedSuspectId = "suspect_marcus"
            ),
            EvidenceDefinition(
                id = "ev_turkish_cigarette",
                code = "EV-13",
                name = "Turkish Cigarette Butt",
                category = EvidenceCategory.FORENSIC,
                summary = "Custom gold-tipped Turkish blend cigarette left smoldering in the balcony ashtray.",
                forensicDetails = "Rare bespoke blend smoked exclusively by Marcus Thorne—placing him directly on the study balcony just before midnight.",
                uvSecretText = "Fresh saliva trace & clove oil smoked within the past hour.",
                visualType = ForensicVisualType.TURKISH_CIGARETTE,
                foundAtLocationName = "Private Study · Balcony Ashtray",
                linkedSuspectId = "suspect_marcus"
            )
        ),
        suspects = listOf(
            SuspectDefinition(
                id = "suspect_elena",
                name = "Elena Vance",
                role = "Concert Violinist · Apt. 4A Neighbor",
                age = 31,
                portraitAssetId = "portrait_elena",
                alibiSummary = "Claims she visited briefly around 9:30 PM to return Julian's Chopin score, left her spare coat behind, and later called the super at 11:50 PM after hearing glass shatter through the wall.",
                initiallyAvailable = true,
                traits = listOf(
                    SuspectTraitDefinition(
                        id = "tr_elena_visit",
                        label = "9:30 PM Visit Confirmed",
                        detail = "Returned borrowed music scores before the storm peaked; coat left on rack.",
                        requiredEvidenceId = "ev_cleaning_stub"
                    ),
                    SuspectTraitDefinition(
                        id = "tr_elena_witness",
                        label = "Heard Male Voice at 11:38 PM",
                        detail = "Heard Julian arguing with a man in a tailored suit before the crash at 11:42 PM.",
                        requiredFlag = "flag_elena_heard_argument"
                    ),
                    SuspectTraitDefinition(
                        id = "tr_elena_emergency",
                        label = "Alerted Building Super",
                        detail = "Telephone memo confirms she dialed the superintendent at 11:50 PM.",
                        requiredEvidenceId = "ev_telephone_memo"
                    )
                ),
                rootDialogueNodeId = "elena_root",
                dialogueNodes = mapOf(
                    "elena_root" to DialogueNode(
                        id = "elena_root",
                        speakerName = "Elena Vance",
                        moodTag = "Guarded",
                        text = "Detective, I told the patrolman everything I know. Julian was my neighbor and patron—I heard shouting from 4B just before midnight, and then glass shattering.",
                        choices = listOf(
                            DialogueChoice(
                                id = "c_elena_1",
                                label = "Ask what time she visited Julian earlier.",
                                nextNodeId = "elena_earlier"
                            ),
                            DialogueChoice(
                                id = "c_elena_2",
                                label = "Press her on the voices she heard through the wall.",
                                nextNodeId = "elena_argument"
                            ),
                            DialogueChoice(
                                id = "c_elena_3",
                                label = "Ask about Julian's business partner.",
                                nextNodeId = "elena_marcus",
                                requiredFlag = "flag_elena_heard_argument"
                            )
                        )
                    ),
                    "elena_earlier" to DialogueNode(
                        id = "elena_earlier",
                        speakerName = "Elena Vance",
                        moodTag = "Composed",
                        text = "Around 9:30 PM. Julian seemed distracted—he kept glancing at his pocket watch and checking the deadbolt on his study door. I left my damp trench coat by mistake when he hurried me out.",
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
                        text = "At 11:38 PM, the gramophone suddenly spiked in volume—Chopin's Nocturne—like someone wanted to mask a shouting match. Four minutes later, a table crashed over. I glimpsed a man in a grey suit stepping onto the stairwell earlier, smoking sweet Turkish tobacco.",
                        setsFlag = "flag_elena_heard_argument",
                        unlocksJournalEntryId = "jr_elena_testimony",
                        choices = listOf(
                            DialogueChoice(
                                id = "c_elena_to_marcus",
                                label = "Did you recognize the man in the grey suit?",
                                nextNodeId = "elena_marcus"
                            ),
                            DialogueChoice(
                                id = "c_elena_back_root",
                                label = "Return to main questioning.",
                                nextNodeId = "elena_root"
                            )
                        )
                    ),
                    "elena_marcus" to DialogueNode(
                        id = "elena_marcus",
                        speakerName = "Elena Vance",
                        moodTag = "Candid",
                        text = "It was Marcus Thorne, Julian's gallery partner. Julian warned me last week that Marcus was forging provenance papers—and threatened to go to the District Attorney tonight.",
                        choices = listOf(
                            DialogueChoice(
                                id = "c_elena_done",
                                label = "Thank you, Miss Vance. Stay available.",
                                nextNodeId = "elena_root"
                            )
                        )
                    )
                ),
                evidenceReactions = mapOf(
                    "ev_cleaning_stub" to EvidenceReaction(
                        responseText = "Yes, that's my dry-cleaning slip from the Conservatory. I hung my trench coat on Julian's brass rack at 9:30 and forgot it in the rush.",
                        moodTag = "Relieved"
                    ),
                    "ev_vinyl_record" to EvidenceReaction(
                        responseText = "That's the exact Chopin record! Someone slammed the needle across it at 11:38 PM right before the shouting turned violent.",
                        moodTag = "Startled",
                        setsFlag = "flag_elena_heard_argument"
                    ),
                    "ev_turkish_cigarette" to EvidenceReaction(
                        responseText = "That's the sweet clove-and-Turkish scent I smelled outside my door! Marcus Thorne always smokes those gold-tipped imports.",
                        moodTag = "Certain"
                    )
                ),
                defaultEvidenceReaction = "I'm sorry, Detective—I didn't see anything like that during my brief visit at 9:30."
            ),
            SuspectDefinition(
                id = "suspect_marcus",
                name = "Marcus Thorne",
                role = "Art Dealer · Mercer & Thorne Gallery",
                age = 42,
                portraitAssetId = "portrait_marcus",
                alibiSummary = "Claims he dropped off paperwork at 10:45 PM, never entered the private study, and was already in a taxi back downtown by 11:00 PM.",
                initiallyAvailable = false,
                unlockRequirement = UnlockRequirement(
                    requiredEvidenceId = "ev_telephone_memo",
                    hintText = "Inspect the Rotary Telephone memo pad in the Living Room to identify 'M.T.'."
                ),
                traits = listOf(
                    SuspectTraitDefinition(
                        id = "tr_marcus_arrived",
                        label = "Buzzed In at 11:15 PM",
                        detail = "Telephone log contradicts his claim that he left at 11:00 PM.",
                        requiredEvidenceId = "ev_telephone_memo"
                    ),
                    SuspectTraitDefinition(
                        id = "tr_marcus_motive",
                        label = "$180,000 Forgery Exposure",
                        detail = "Julian's ledger & police affidavit name Marcus in three falsified oil sales.",
                        requiredEvidenceId = "ev_police_affidavit"
                    ),
                    SuspectTraitDefinition(
                        id = "tr_marcus_balcony",
                        label = "Smoked on Study Balcony",
                        detail = "Gold-tipped Turkish cigarette & size-10 boot prints tie him to the escape route.",
                        requiredEvidenceId = "ev_turkish_cigarette"
                    )
                ),
                rootDialogueNodeId = "marcus_root",
                dialogueNodes = mapOf(
                    "marcus_root" to DialogueNode(
                        id = "marcus_root",
                        speakerName = "Marcus Thorne",
                        moodTag = "Calculating",
                        text = "Keep this brief, Detective. Julian and I are partners, not enemies. I stopped by before eleven, we had a polite drink, and I left him perfectly fine. Check with the doorman if you doubt me.",
                        choices = listOf(
                            DialogueChoice(
                                id = "c_marcus_1",
                                label = "Ask why Julian's log says you arrived at 11:15 PM.",
                                nextNodeId = "marcus_time",
                                requiredEvidenceId = "ev_telephone_memo"
                            ),
                            DialogueChoice(
                                id = "c_marcus_2",
                                label = "Ask if he ever stepped into Julian's Private Study.",
                                nextNodeId = "marcus_study"
                            ),
                            DialogueChoice(
                                id = "c_marcus_3",
                                label = "Confront him about the $180,000 ledger discrepancies.",
                                nextNodeId = "marcus_forgeries",
                                requiredEvidenceId = "ev_provenance_ledger"
                            )
                        )
                    ),
                    "marcus_time" to DialogueNode(
                        id = "marcus_time",
                        speakerName = "Marcus Thorne",
                        moodTag = "Defensive",
                        text = "Julian's eyesight was failing—he probably misread his own clock! Even if it was 11:15, I stayed ten minutes at most. I was miles away by 11:30.",
                        choices = listOf(
                            DialogueChoice(
                                id = "c_marcus_back_1",
                                label = "Present physical evidence from the scene instead.",
                                nextNodeId = "marcus_root"
                            )
                        )
                    ),
                    "marcus_study" to DialogueNode(
                        id = "marcus_study",
                        speakerName = "Marcus Thorne",
                        moodTag = "Cool",
                        text = "Julian kept that oak study locked like a vault. I've never even set foot on his balcony, and I certainly don't climb fire escapes in a bespoke suit.",
                        choices = listOf(
                            DialogueChoice(
                                id = "c_marcus_back_2",
                                label = "Return to questioning.",
                                nextNodeId = "marcus_root"
                            )
                        )
                    ),
                    "marcus_forgeries" to DialogueNode(
                        id = "marcus_forgeries",
                        speakerName = "Marcus Thorne",
                        moodTag = "Hostile",
                        text = "Careful, Detective. Those ledger entries are bookkeeping disputes, not crimes. Unless you have a sworn warrant or physical proof placing me in that room at midnight, my lawyer ends this conversation.",
                        choices = listOf(
                            DialogueChoice(
                                id = "c_marcus_back_3",
                                label = "Press on with physical evidence.",
                                nextNodeId = "marcus_root"
                            )
                        )
                    )
                ),
                evidenceReactions = mapOf(
                    "ev_shattered_watch" to EvidenceReaction(
                        responseText = "11:42 PM?! Wait—that watch could have stopped anytime! Those grey wool fibers on the clasp don't prove anything... dozens of men wear charcoal suits!",
                        moodTag = "Rattled",
                        setsFlag = "flag_marcus_watch_confronted",
                        unlocksJournalEntryId = "jr_alibi_cracking"
                    ),
                    "ev_turkish_cigarette" to EvidenceReaction(
                        responseText = "Impossible... I threw—no, Julian must have kept a spare pack of my Turkish blends in his study! You can't tie a cigarette butt in an ashtray to midnight!",
                        moodTag = "Cornered",
                        setsFlag = "flag_marcus_smoke_confronted",
                        breaksAlibi = true,
                        unlocksJournalEntryId = "jr_alibi_shattered"
                    ),
                    "ev_police_affidavit" to EvidenceReaction(
                        responseText = "Where did you get that?! He swore he wouldn't file it until morning! If that affidavit reaches the District Attorney, everything I built collapses—",
                        moodTag = "Panicked",
                        setsFlag = "flag_marcus_affidavit_confronted",
                        breaksAlibi = true,
                        unlocksJournalEntryId = "jr_alibi_shattered"
                    ),
                    "ev_crystal_glass" to EvidenceReaction(
                        responseText = "Chloral hydrate? I poured myself whiskey, not Merlot. Why would you accuse me of drugging my own partner?",
                        moodTag = "Evasive"
                    )
                ),
                defaultEvidenceReaction = "That proves nothing about me, Detective. Stick to facts, not guesswork."
            )
        ),
        journalEntries = listOf(
            JournalEntryDefinition(
                id = "jr_case_opened",
                timestampLabel = "00:10",
                title = "Arrival at Apartment 4B",
                body = "Julian Mercer was found unconscious on the living room rug with the front door bolted from inside. Search the room carefully—pan and zoom across the desk, rug, and coat rack.",
                categoryTag = "CASE BRIEF"
            ),
            JournalEntryDefinition(
                id = "jr_desk_meeting",
                timestampLabel = "EV-01",
                title = "Midnight Settlement Planned",
                body = "A torn concert program on Julian's desk notes a 23:42 meeting. UV light exposed a pressed imprint: 'M.T. owes $180,000 by midnight.'",
                categoryTag = "LEAD"
            ),
            JournalEntryDefinition(
                id = "jr_brass_key",
                timestampLabel = "EV-03",
                title = "Brass Key Under the Phonograph",
                body = "Hidden beneath the scratched Chopin record was a small warded brass key. Try it on the locked mahogany desk drawer.",
                categoryTag = "KEY ITEM"
            ),
            JournalEntryDefinition(
                id = "jr_ledger_forgeries",
                timestampLabel = "EV-04",
                title = "Forged Provenance Scheme",
                body = "Inside the desk drawer, a red ledger exposes $180,000 in forged gallery provenance certificates linked to 'M.T.' Also recovered the heavy Iron Study Key.",
                categoryTag = "MOTIVE"
            ),
            JournalEntryDefinition(
                id = "jr_sedative_wine",
                timestampLabel = "EV-05",
                title = "Drugged Merlot",
                body = "UV inspection of the shattered crystal glass detected chloral hydrate sedative crystals. The attacker first tried to sedate Julian quietly.",
                categoryTag = "FORENSICS"
            ),
            JournalEntryDefinition(
                id = "jr_time_of_struggle",
                timestampLabel = "EV-06",
                title = "Struggle Frozen at 11:42 PM",
                body = "Julian's shattered wristwatch stopped at 11:42 PM with grey wool fibers pinched in the clasp—pinpointing the exact minute of the assault.",
                categoryTag = "TIMELINE"
            ),
            JournalEntryDefinition(
                id = "jr_marcus_summoned",
                timestampLabel = "EV-07",
                title = "Marcus Thorne Visited at 11:15 PM",
                body = "Telephone notes confirm 'M.T.' (Marcus Thorne) arrived at 11:15 PM. You can now interview Marcus Thorne in the Suspects tab.",
                categoryTag = "SUSPECT"
            ),
            JournalEntryDefinition(
                id = "jr_elena_coat",
                timestampLabel = "EV-08",
                title = "Elena's Spare Trench Coat",
                body = "A conservatory cleaning stub confirms neighbor Elena Vance left her coat behind during an earlier 9:30 PM visit.",
                categoryTag = "ALIBI"
            ),
            JournalEntryDefinition(
                id = "jr_safe_hint",
                timestampLabel = "CLUE",
                title = "Safe Combination Hint",
                body = "Behind the crooked oil portrait, Julian penciled: 'Safe = Watch Time.' Check the shattered watch for the 4-digit code.",
                categoryTag = "PUZZLE"
            ),
            JournalEntryDefinition(
                id = "jr_study_unlocked",
                timestampLabel = "ACCESS",
                title = "Private Study Unbolted",
                body = "Used the Iron Study Passkey to unlock the Oak Study Door. Navigate to the Private Study & Balcony to continue searching.",
                categoryTag = "LOCATION"
            ),
            JournalEntryDefinition(
                id = "jr_affidavit_found",
                timestampLabel = "EV-10",
                title = "Sworn Police Affidavit",
                body = "Cracked the steel safe (1142). Inside was Julian's notarized fraud affidavit naming Marcus Thorne—about to be filed with the DA at dawn.",
                categoryTag = "MOTIVE"
            ),
            JournalEntryDefinition(
                id = "jr_balcony_escape",
                timestampLabel = "EV-11",
                title = "Locked-Room Mystery Solved",
                body = "Size-10 muddy boot prints with fire-escape rust lead onto the balcony. The culprit bolted the front door and fled down the iron fire escape.",
                categoryTag = "FORENSICS"
            ),
            JournalEntryDefinition(
                id = "jr_uv_proof",
                timestampLabel = "EV-12",
                title = "Macro UV Forgery Proof",
                body = "Julian photographed the forged signature under UV light on his drafting bench—irrefutable proof against Thorne Gallery.",
                categoryTag = "FORENSICS"
            ),
            JournalEntryDefinition(
                id = "jr_turkish_smoke",
                timestampLabel = "EV-13",
                title = "Smoldering Turkish Cigarette",
                body = "A freshly extinguished gold-tipped Turkish cigarette sits in the balcony ashtray—Marcus Thorne's signature smoke.",
                categoryTag = "SMOKING GUN"
            ),
            JournalEntryDefinition(
                id = "jr_elena_testimony",
                timestampLabel = "INTERVIEW",
                title = "Elena Heard Argument at 11:38 PM",
                body = "Elena Vance heard someone crank up the gramophone at 11:38 PM to drown out an argument with a man in a grey suit.",
                categoryTag = "TESTIMONY"
            ),
            JournalEntryDefinition(
                id = "jr_alibi_cracking",
                timestampLabel = "CONFRONT",
                title = "Marcus's Timeline Crumbles",
                body = "Confronting Marcus with the 11:42 PM wristwatch visibly rattled his 11:00 PM departure claim.",
                categoryTag = "BREAKTHROUGH"
            ),
            JournalEntryDefinition(
                id = "jr_alibi_shattered",
                timestampLabel = "SOLVED LEAD",
                title = "Alibi Shattered",
                body = "Confronted with physical study evidence, Marcus Thorne panicked—exposing his presence on the balcony and his desperation over the affidavit. Submit your final Deduction!",
                categoryTag = "BREAKTHROUGH"
            )
        ),
        deductionPuzzle = DeductionPuzzleDefinition(
            prompt = "Synthesize the physical evidence, timeline, and suspect interviews to close Case #01.",
            minEvidenceRequired = 8,
            culpritOptions = listOf(
                DeductionOption("suspect_marcus", "Marcus Thorne", "Business partner · Gallery dealer"),
                DeductionOption("suspect_elena", "Elena Vance", "Neighbor · Apt. 4A Violinist"),
                DeductionOption("unknown_burglar", "Opportunist Cat Burglar", "Random fire-escape intruder")
            ),
            motiveOptions = listOf(
                DeductionOption(
                    "motive_forgery",
                    "Silence DA Fraud Affidavit ($180k Forgery)",
                    "Stop Julian from submitting notarized forgery proof to the District Attorney"
                ),
                DeductionOption(
                    "motive_music",
                    "Missing Rare Chopin Manuscript",
                    "Steal a borrowed conservatory score before dawn"
                ),
                DeductionOption(
                    "motive_robbery",
                    "Petty Cash Robbery",
                    "Steal loose cash and jewelry from the living room"
                )
            ),
            keyEvidenceOptions = listOf(
                DeductionOption(
                    "ev_turkish_cigarette",
                    "EV-13 · Turkish Cigarette & Study Affidavit",
                    "Places Marcus directly on the study balcony after 11:42 PM alongside his motive"
                ),
                DeductionOption(
                    "ev_cleaning_stub",
                    "EV-08 · Conservatory Cleaning Stub",
                    "Dry-cleaning receipt left in the entryway coat"
                ),
                DeductionOption(
                    "ev_vinyl_record",
                    "EV-02 · Scratched Nocturne Disc",
                    "Damaged shellac record on the living room phonograph"
                )
            ),
            correctCulpritId = "suspect_marcus",
            correctMotiveId = "motive_forgery",
            correctKeyEvidenceId = "ev_turkish_cigarette",
            closingNarrative = "CASE CLOSED — Marcus Thorne arrived at 11:15 PM, spiked Julian's Merlot with chloral hydrate, and cranked the Chopin record at 11:38 PM when Julian confronted him over the $180,000 forged provenance certificates. After knocking Julian down at 11:42 PM—shattering his wristwatch—Marcus unlocked the study, opened the wall safe (1142), smoked a Turkish cigarette on the balcony while scanning the DA affidavit, and descended the fire escape in size-10 boots to stage a locked room. Faced with his Turkish cigarette, boot impressions, and the UV forgery prints, Marcus Thorne was arrested at dawn."
        )
    )
}

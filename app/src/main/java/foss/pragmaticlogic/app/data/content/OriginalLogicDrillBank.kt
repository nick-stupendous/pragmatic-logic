package foss.pragmaticlogic.app.data.content

data class OriginalDrillItem(
    val id: String,
    val unit: String,
    val prompt: String,
    val options: List<String>,
    val answerIndex: Int,
    val rationale: String,
)

object OriginalLogicDrillBank {
    val items: List<OriginalDrillItem> = listOf(
        OriginalDrillItem(
            id = "u1_01",
            unit = "Arguments & Structure",
            prompt = "Every cedar canoe I have paddled tracks straight, so the cedar canoe we launch this morning will track straight too.",
            options = listOf("Inductive prediction", "Deductive modus ponens", "Non-argument report", "Formal contradiction"),
            answerIndex = 0,
            rationale = "Past observed instances support a probable prediction about the next case."
        ),
        OriginalDrillItem(
            id = "u1_02",
            unit = "Arguments & Structure",
            prompt = "The sidewalk is wet because the sprinklers ran before dawn.",
            options = listOf("Explanation (non-argument)", "Deductive valid argument", "Weak analogy", "Slippery slope"),
            answerIndex = 0,
            rationale = "Both facts are accepted; the clause after 'because' gives the cause rather than proving a disputed claim."
        ),
        OriginalDrillItem(
            id = "u1_03",
            unit = "Arguments & Structure",
            prompt = "All of the marbles in the pouch are green because the single marble I drew is green.",
            options = listOf("Argument (inductive generalization)", "Non-argument conditional", "Purely ceremonial remark", "Verbal dispute"),
            answerIndex = 0,
            rationale = "An observed sample is offered as evidence for a claim about the whole pouch."
        ),
        OriginalDrillItem(
            id = "u1_04",
            unit = "Arguments & Structure",
            prompt = "If I draw one amber bead from the jar, the remaining beads in the jar are amber too.",
            options = listOf("Non-argument (single conditional statement)", "Deductive valid syllogism", "Strong inductive argument", "Sound argument"),
            answerIndex = 0,
            rationale = "A standalone 'if...then' sentence asserts a conditional link without affirming the antecedent."
        ),
        OriginalDrillItem(
            id = "u1_05",
            unit = "Arguments & Structure",
            prompt = "The crate must be packed with cedar shavings.",
            options = listOf("Non-argument (unsupported assertion)", "Valid categorical syllogism", "Inductive analogy", "Modus tollens"),
            answerIndex = 0,
            rationale = "A single statement with no premises offered in support is not an argument."
        ),
        OriginalDrillItem(
            id = "u1_06",
            unit = "Arguments & Structure",
            prompt = "Oatmeal is heart-healthy since it contains soluble fiber.",
            options = listOf("Missing major premise: Soluble fiber is heart-healthy", "Missing minor premise: Oats are grains", "Missing conclusion", "No missing component"),
            answerIndex = 0,
            rationale = "Linking 'soluble fiber' (middle term) to 'heart-healthy' (major term) supplies the unstated major premise."
        ),
        OriginalDrillItem(
            id = "u1_07",
            unit = "Arguments & Structure",
            prompt = "No lanternfish live in freshwater ponds, and every brook trout lives in freshwater ponds.",
            options = listOf("Missing conclusion: No brook trout is a lanternfish", "Missing major premise", "Missing minor premise", "Invalid pair of premises"),
            answerIndex = 0,
            rationale = "Both premises are stated; the unstated E-conclusion links brook trout and lanternfish."
        ),
        OriginalDrillItem(
            id = "u1_08",
            unit = "Arguments & Structure",
            prompt = "Botany seminars are engaging because they involve field sketching.",
            options = listOf("Missing major premise: Activities involving field sketching are engaging", "Missing minor premise: Botany uses microscopes", "Missing conclusion", "No missing component"),
            answerIndex = 0,
            rationale = "The predicate of the conclusion ('engaging') belongs in the unstated major premise."
        ),
        OriginalDrillItem(
            id = "u1_09",
            unit = "Validity & Soundness",
            prompt = "If the pressure valve sticks, the boiler shuts down. The boiler shut down; therefore the pressure valve stuck.",
            options = listOf("Deductive Invalid (DI)", "Deductive Valid (DV)", "Inductive Strong (IS)", "Inductive Weak (IW)"),
            answerIndex = 0,
            rationale = "Affirming the consequent fails deductively because another cause could shut down the boiler."
        ),
        OriginalDrillItem(
            id = "u1_10",
            unit = "Validity & Soundness",
            prompt = "Crate X is heavier than Crate Y, and Crate Z is lighter than Crate X. Therefore, Crate Y is heavier than Crate Z.",
            options = listOf("Invalid", "Valid", "Sound", "Cogent"),
            answerIndex = 0,
            rationale = "Both Y and Z are lighter than X, leaving the comparison between Y and Z undetermined."
        ),
        OriginalDrillItem(
            id = "u1_11",
            unit = "Validity & Soundness",
            prompt = "At least one gemstone in the drawer is green. Therefore, not all gemstones in the drawer are ruby-red.",
            options = listOf("Valid", "Invalid", "Neither argument nor claim", "Amphiboly"),
            answerIndex = 0,
            rationale = "One green stone rules out every stone in the drawer being ruby-red."
        ),
        OriginalDrillItem(
            id = "u1_12",
            unit = "Validity & Soundness",
            prompt = "Not all bicycles in the rack are blue. Therefore, at least one bicycle in the rack is yellow.",
            options = listOf("Invalid", "Valid", "Sound", "Cogent"),
            answerIndex = 0,
            rationale = "A non-blue bicycle could be black, silver, or green rather than yellow."
        ),
        OriginalDrillItem(
            id = "u1_13",
            unit = "Validity & Soundness",
            prompt = "From a standard 52-card deck without jokers, all 13 diamonds have been drawn. The next card drawn is red; therefore it is a heart.",
            options = listOf("Deductive Valid (DV)", "Deductive Invalid (DI)", "Inductive Weak (IW)", "Gambler's fallacy"),
            answerIndex = 0,
            rationale = "With every diamond removed, hearts are the only red cards left in the deck."
        ),
        OriginalDrillItem(
            id = "u1_14",
            unit = "Validity & Soundness",
            prompt = "From a standard 52-card deck without jokers, all four aces have been drawn. Therefore, the next card drawn will not be an ace.",
            options = listOf("Deductive Valid (DV)", "Inductive Weak (IW)", "Inductive Strong (IS)", "Deductive Invalid (DI)"),
            answerIndex = 0,
            rationale = "Zero aces remain in the deck, so the conclusion follows with certainty."
        ),
        OriginalDrillItem(
            id = "u1_15",
            unit = "Validity & Soundness",
            prompt = "From a standard 52-card deck without jokers, the ace through eight of hearts are drawn in order. Therefore, the ninth card will be the nine of hearts.",
            options = listOf("Inductive Weak (IW)", "Deductive Valid (DV)", "Inductive Strong (IS)", "Sound"),
            answerIndex = 0,
            rationale = "Forty-four cards remain in a shuffled deck, so drawing one specific card has probability 1/44."
        ),
        OriginalDrillItem(
            id = "u1_16",
            unit = "Validity & Soundness",
            prompt = "True or False: If an argument is valid, its conclusion can be false only if at least one premise is false.",
            options = listOf("True", "False"),
            answerIndex = 0,
            rationale = "By definition, a valid argument cannot have all true premises and a false conclusion."
        ),
        OriginalDrillItem(
            id = "u1_17",
            unit = "Validity & Soundness",
            prompt = "True or False: An argument with all true premises and a true conclusion must be sound.",
            options = listOf("False", "True"),
            answerIndex = 0,
            rationale = "If the logical form is invalid, true premises and a true conclusion do not make the argument sound."
        ),
        OriginalDrillItem(
            id = "u1_18",
            unit = "Validity & Soundness",
            prompt = "True or False: An unsound argument with false premises must be invalid.",
            options = listOf("False", "True"),
            answerIndex = 0,
            rationale = "A valid argument with a false premise is unsound while remaining valid."
        ),
        OriginalDrillItem(
            id = "u1_19",
            unit = "Validity & Soundness",
            prompt = "True or False: The middle term of a syllogism may appear in the conclusion.",
            options = listOf("False", "True"),
            answerIndex = 0,
            rationale = "The middle term links the two premises and never appears in the conclusion."
        ),
        OriginalDrillItem(
            id = "u1_20",
            unit = "Validity & Soundness",
            prompt = "Every six-legged insect has feathers, and ants have six legs; therefore ants have feathers.",
            options = listOf("Deductive Valid (DV)", "Deductive Invalid (DI)", "Inductive Strong (IS)", "Inductive Weak (IW)"),
            answerIndex = 0,
            rationale = "Validity depends on form alone: if both premises were true, the conclusion would have to be true."
        ),
        OriginalDrillItem(
            id = "u1_21",
            unit = "Validity & Soundness",
            prompt = "Roughly 34 of 50 regional depots sit near a rail junction, so the depot in the northern valley probably sits near a rail junction.",
            options = listOf("Inductive Strong (IS)", "Deductive Valid (DV)", "Deductive Invalid (DI)", "Inductive Weak (IW)"),
            answerIndex = 0,
            rationale = "A 68% base rate makes the conclusion more likely than not without guaranteeing it."
        ),
        OriginalDrillItem(
            id = "u2_01",
            unit = "Categorical Logic",
            prompt = "Classify: 'Some winter squash keep until March.'",
            options = listOf("I proposition (particular affirmative)", "A proposition (universal affirmative)", "E proposition (universal negative)", "O proposition (particular negative)"),
            answerIndex = 0,
            rationale = "'Some S are P' asserts that at least one member of S belongs to P."
        ),
        OriginalDrillItem(
            id = "u2_02",
            unit = "Categorical Logic",
            prompt = "Classify: 'Some commuters are not patient drivers.'",
            options = listOf("O proposition (particular negative)", "E proposition (universal negative)", "I proposition (particular affirmative)", "A proposition (universal affirmative)"),
            answerIndex = 0,
            rationale = "'Some S are not P' excludes at least one member of S from P."
        ),
        OriginalDrillItem(
            id = "u2_03",
            unit = "Categorical Logic",
            prompt = "Rewrite 'Only licensed pilots may fly solo gliders' in standard categorical form.",
            options = listOf("All solo glider pilots are licensed pilots", "All licensed pilots are solo glider pilots", "No licensed pilots are solo glider pilots", "Some solo glider pilots are not licensed pilots"),
            answerIndex = 0,
            rationale = "'Only A are B' translates to 'All B are A'."
        ),
        OriginalDrillItem(
            id = "u2_04",
            unit = "Categorical Logic",
            prompt = "What is the converse of 'No glaciers are tropical forests'?",
            options = listOf("No tropical forests are glaciers", "All tropical forests are non-glaciers", "Some tropical forests are glaciers", "No non-tropical forests are non-glaciers"),
            answerIndex = 0,
            rationale = "Conversion swaps subject and predicate; it preserves truth value for E and I statements."
        ),
        OriginalDrillItem(
            id = "u2_05",
            unit = "Categorical Logic",
            prompt = "What is the obverse of 'All copper wires are conductors'?",
            options = listOf("No copper wires are non-conductors", "All conductors are copper wires", "No conductors are copper wires", "Some copper wires are not conductors"),
            answerIndex = 0,
            rationale = "Obversion flips quality (A to E) and replaces the predicate with its complement."
        ),
        OriginalDrillItem(
            id = "u2_06",
            unit = "Categorical Logic",
            prompt = "What is the contrapositive of 'Some notebooks are not lined items'?",
            options = listOf("Some non-lined items are not non-notebooks", "Some lined items are not notebooks", "All non-lined items are non-notebooks", "No lined items are notebooks"),
            answerIndex = 0,
            rationale = "Contraposition swaps both terms and complements each; it preserves truth value for A and O statements."
        ),
        OriginalDrillItem(
            id = "u2_07",
            unit = "Language & Meaning",
            prompt = "How are muddy hoofprints along a creek bank classified?",
            options = listOf("Natural sign", "Conventional symbol", "Neither sign nor symbol", "Directive utterance"),
            answerIndex = 0,
            rationale = "Tracks are causally left behind by an animal rather than assigned by convention."
        ),
        OriginalDrillItem(
            id = "u2_08",
            unit = "Language & Meaning",
            prompt = "How is the printed word 'harbor' classified?",
            options = listOf("Symbol", "Natural sign", "Neither sign nor symbol", "Ostensive gesture"),
            answerIndex = 0,
            rationale = "Words signify meanings through shared linguistic convention."
        ),
        OriginalDrillItem(
            id = "u2_09",
            unit = "Language & Meaning",
            prompt = "How is a standalone birch tree growing in a meadow classified?",
            options = listOf("Neither sign nor symbol", "Conventional symbol", "Natural sign of winter", "Emotive expression"),
            answerIndex = 0,
            rationale = "An ordinary object considered by itself is neither a causal indicator nor a conventional symbol."
        ),
        OriginalDrillItem(
            id = "u2_10",
            unit = "Language & Meaning",
            prompt = "What is the primary function of 'Please lock the greenhouse gate before sunset'?",
            options = listOf("Directive", "Informative", "Ceremonial", "Emotive"),
            answerIndex = 0,
            rationale = "Directive language aims to prompt or guide an action."
        ),
        OriginalDrillItem(
            id = "u2_11",
            unit = "Language & Meaning",
            prompt = "What is the primary function of a server greeting guests with 'Good evening, how are you tonight?'",
            options = listOf("Ceremonial", "Informative", "Directive", "Logical proof"),
            answerIndex = 0,
            rationale = "Polite greetings maintain social rapport rather than requesting a literal medical report."
        ),
        OriginalDrillItem(
            id = "u2_12",
            unit = "Language & Meaning",
            prompt = "Two speakers disagree because one uses 'fast' to mean high top speed and the other means quick acceleration.",
            options = listOf("Verbal dispute", "Real factual dispute", "Formal contradiction", "Slippery slope"),
            answerIndex = 0,
            rationale = "Clarifying the two distinct senses of the word dissolves the apparent disagreement."
        ),
        OriginalDrillItem(
            id = "u2_13",
            unit = "Language & Meaning",
            prompt = "Which term is vague rather than ambiguous?",
            options = listOf("Tall", "Bank (river edge vs. lender)", "Bat (animal vs. club)", "Crane (bird vs. hoist)"),
            answerIndex = 0,
            rationale = "A vague term has blurry borderline cases rather than two separate dictionary meanings."
        ),
        OriginalDrillItem(
            id = "u3_01",
            unit = "Fallacies",
            prompt = "Every brick in this kiln batch weighs four pounds, so the entire pallet weighs four pounds.",
            options = listOf("Composition", "Division", "Amphiboly", "Equivocation"),
            answerIndex = 0,
            rationale = "Composition transfers a property of individual parts onto the whole collection."
        ),
        OriginalDrillItem(
            id = "u3_02",
            unit = "Fallacies",
            prompt = "That orchestra has performed for over a century, so its newest violinist must be over a century old.",
            options = listOf("Division", "Composition", "Hasty generalization", "False dilemma"),
            answerIndex = 0,
            rationale = "Division transfers a property of the whole group onto an individual member."
        ),
        OriginalDrillItem(
            id = "u3_03",
            unit = "Fallacies",
            prompt = "A ruler belongs on a drafting desk, and our town mayor is a ruler, so our mayor belongs on a drafting desk.",
            options = listOf("Equivocation", "Amphiboly", "Division", "Denying the antecedent"),
            answerIndex = 0,
            rationale = "Equivocation shifts between two meanings of a single word ('measuring strip' vs. 'leader')."
        ),
        OriginalDrillItem(
            id = "u3_04",
            unit = "Fallacies",
            prompt = "Sign outside a repair shop: 'Bring in broken watches and batteries we will discard at no fee.'",
            options = listOf("Amphiboly", "Equivocation", "Composition", "Appeal to tradition"),
            answerIndex = 0,
            rationale = "Amphiboly arises from loose sentence grammar that permits two readings."
        ),
        OriginalDrillItem(
            id = "u3_05",
            unit = "Fallacies",
            prompt = "If it hailed last night, the tomatoes are bruised. It did not hail last night, so the tomatoes are unbruised.",
            options = listOf("Denying the antecedent", "Affirming the consequent", "Modus tollens", "False cause"),
            answerIndex = 0,
            rationale = "Negating the 'if' clause does not rule out other causes of bruised fruit."
        ),
        OriginalDrillItem(
            id = "u3_06",
            unit = "Fallacies",
            prompt = "Two hikers from that town forgot a map, so nobody in that town knows how to navigate.",
            options = listOf("Hasty generalization", "Sweeping generalization", "False analogy", "Appeal to popularity"),
            answerIndex = 0,
            rationale = "Two cases are far too small a sample to support a claim about the whole town."
        ),
        OriginalDrillItem(
            id = "u3_07",
            unit = "Fallacies",
            prompt = "Running through a red light is illegal, so the ambulance driver broke the law while rushing to the hospital.",
            options = listOf("Sweeping generalization", "Hasty generalization", "Equivocation", "Gambler's fallacy"),
            answerIndex = 0,
            rationale = "A general rule is applied rigidly to an explicit emergency exception."
        ),
        OriginalDrillItem(
            id = "u3_08",
            unit = "Fallacies",
            prompt = "A municipal library works just like a retail chain, so it should drop every book that does not turn a quarterly profit.",
            options = listOf("False analogy", "Appeal to tradition", "Composition", "Amphiboly"),
            answerIndex = 0,
            rationale = "Libraries and retail chains differ in core purpose, weakening the comparison."
        ),
        OriginalDrillItem(
            id = "u3_09",
            unit = "Fallacies",
            prompt = "We should keep printing paper schedules because that is how our depot printed them fifty years ago.",
            options = listOf("Appeal to tradition", "Appeal to popularity", "Slippery slope", "False cause"),
            answerIndex = 0,
            rationale = "Age or custom alone does not establish that a practice remains best."
        ),
        OriginalDrillItem(
            id = "u3_10",
            unit = "Fallacies",
            prompt = "A survey shows 58% of callers prefer the new trail marker color, so that color must be the most visible in fog.",
            options = listOf("Appeal to popularity", "Appeal to unqualified authority", "Division", "Denying the antecedent"),
            answerIndex = 0,
            rationale = "Majority preference does not prove an optical visibility claim."
        ),
        OriginalDrillItem(
            id = "u3_11",
            unit = "Fallacies",
            prompt = "Either we ban all evening concerts in the park or nobody in the neighborhood will ever sleep again.",
            options = listOf("False dilemma", "Slippery slope", "False cause", "Appeal to tradition"),
            answerIndex = 0,
            rationale = "Moderate options such as volume caps or curfews are omitted."
        ),
        OriginalDrillItem(
            id = "u3_12",
            unit = "Fallacies",
            prompt = "If we let cyclists use the park trail on Sundays, soon delivery vans will be driving through flowerbeds.",
            options = listOf("Slippery slope", "False dilemma", "Composition", "Weak analogy"),
            answerIndex = 0,
            rationale = "An extreme chain of outcomes is asserted without evidence that the first step triggers the rest."
        ),
        OriginalDrillItem(
            id = "u3_13",
            unit = "Fallacies",
            prompt = "Warm coastal towns report higher ice cream sales and higher sunburn rates, so eating ice cream causes sunburns.",
            options = listOf("False cause", "Hasty generalization", "Equivocation", "Division"),
            answerIndex = 0,
            rationale = "A shared third factor (sunny weather) drives both figures."
        ),
        OriginalDrillItem(
            id = "u3_14",
            unit = "Fallacies",
            prompt = "A concert pianist endorsed this herbal joint tonic on a podcast, so clinical trials are unnecessary.",
            options = listOf("Appeal to unqualified authority", "Appeal to tradition", "Composition", "Amphiboly"),
            answerIndex = 0,
            rationale = "Expertise in music does not establish medical evidence."
        ),
        OriginalDrillItem(
            id = "u3_15",
            unit = "Fallacies",
            prompt = "Some kitchen spices are imported and some kitchen spices are sweet, so some imported spices are sweet.",
            options = listOf("Formal fallacy", "Informal fallacy (amphiboly)", "Informal fallacy (division)", "Valid categorical syllogism"),
            answerIndex = 0,
            rationale = "The error lies purely in the logical form: the middle term is undistributed in both premises."
        ),
        OriginalDrillItem(
            id = "u3_16",
            unit = "Fallacies",
            prompt = "Classify: 'Ignore our neighbor's critique of the drainage plan because he never finished trade school.'",
            options = listOf("Informal fallacy", "Formal fallacy", "Valid modus tollens", "Sound categorical syllogism"),
            answerIndex = 0,
            rationale = "Dismissing an argument by attacking the speaker's background is an informal relevance fallacy."
        ),
    )
}

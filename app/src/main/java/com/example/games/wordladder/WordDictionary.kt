package com.example.games.wordladder

object WordDictionary {

  val FOUR_LETTER_WORDS: Set<String> = setOf(
    "COLD", "CORD", "CARD", "WARD", "WARM", "WORM", "WORD", "WOOD", "GOOD", "FOOD",
    "FOOT", "BOOT", "BOAT", "BEAT", "BEAR", "BEER", "BEEF", "BEES", "SEES", "SEEK",
    "LEAD", "LOAD", "GOAD", "GOLD", "HOLD", "HOLE", "POLE", "POLL", "PULL", "PULL",
    "HEAD", "HEAL", "TEAL", "TELL", "TALL", "TAIL", "FAIL", "FALL", "CALL", "CALM",
    "WORK", "FORK", "PORK", "PARK", "PART", "PAST", "PLAT", "PLAY", "PRAY", "GRAY",
    "FIRE", "FORE", "FORT", "FORD", "LORD", "LARD", "LAID", "LATE", "FATE", "HATE",
    "HAVE", "GAVE", "GATE", "GAME", "SAME", "SOME", "COME", "CONE", "BONE", "BARE",
    "DARK", "DART", "DIRT", "BIRD", "BARD", "HARD", "HARE", "CARE", "CURE", "PURE",
    "ROPE", "RODE", "RIDE", "SIDE", "SITE", "BITE", "BATE", "BAKE", "MAKE", "WAKE",
    "SHIP", "SHOP", "SHOT", "SLOT", "SLOW", "BLOW", "FLOW", "FOWL", "FOUL", "FOOL",
    "LUCK", "LACK", "LOCK", "LOOK", "COOK", "COOL", "COAL", "COAT", "CHAT", "THAT",
    "THIS", "THIN", "CHIN", "COIN", "JOIN", "LOIN", "LION", "LINE", "LIME", "TIME",
    "TAME", "TEAM", "TEAR", "FEAR", "DEAR", "DEAL", "MEAL", "MEAT", "MEET", "FEET",
    "FREE", "TREE", "TRUE", "BLUE", "GLUE", "CLUE", "CLUB", "CLAP", "FLAP", "FLAT",
    "FAST", "LAST", "LOST", "POST", "PORT", "POET", "PEST", "REST", "NEST", "BEST",
    "BELL", "BALL", "BALE", "SALE", "SOUL", "SOUR", "FOUR", "FOUL", "FILL", "FILE",
    "MILE", "MALE", "MOLE", "MORE", "MARK", "MASK", "TASK", "TANK", "TALK", "TOLL",
    "TILL", "WILL", "WIND", "WINE", "WIDE", "WIFE", "LIFE", "LIKE", "LAKE", "LANE",
    "LONE", "LONG", "SONG", "SANG", "RING", "KING", "WING", "WISH", "FISH", "DISH",
    "DUCK", "DECK", "DESK", "DUSK", "RUSH", "RUST", "MUST", "MIST", "MOST", "COST",
    "CAST", "EAST", "EASY", "EARN", "BARN", "BORN", "HORN", "CORN", "CORN", "COIN",
    "RAIN", "GAIN", "PAIN", "PALE", "PACE", "RACE", "RICE", "RICH", "MUCH", "SUCH",
    "SICK", "SILK", "SINK", "SING", "WING", "WORM", "WARM", "WASH", "WISH", "WEST",
    "WALL", "FALL", "HALL", "TALL", "TELL", "BELL", "BULL", "BALL", "BALD", "BOLD",
    "COLD", "FOLD", "MOLD", "GOLD", "GOLF", "WOLF", "WOOD", "GOOD", "MOOD", "MOON",
    "NOON", "SOON", "SEEN", "SEED", "FEED", "FEEL", "HEEL", "HERO", "HERD", "HERE",
    "HARE", "HARE", "HART", "HURT", "HUNT", "HINT", "PINT", "PINK", "PANK", "POND",
    "FIND", "FINE", "MINE", "MINT", "MINK", "SINK", "SLIP", "CLIP", "CLOP", "CROP",
    "DROP", "DRIP", "GRIP", "TRIP", "TRAP", "WRAP", "SWAP", "SNAP", "SNIP", "SHIP"
  )

  val THREE_LETTER_WORDS: Set<String> = setOf(
    "CAT", "COT", "DOT", "DOG", "FOG", "FIG", "PIG", "PIN", "PAN", "PEN",
    "PET", "POT", "HOT", "HAT", "BAT", "BAG", "BIG", "BUG", "RUG", "RUN",
    "SUN", "SON", "WON", "ONE", "ORE", "ARE", "ART", "ARM", "AIM", "AIR",
    "SIR", "SIT", "SET", "NET", "NOT", "NUT", "CUT", "CUP", "CAP", "MAP",
    "MAN", "MEN", "MET", "MAT", "RAT", "ROT", "ROW", "BOW", "BOX", "FOX",
    "FIX", "FIT", "LIT", "LOT", "LOG", "LEG", "LET", "GET", "GOT", "GOD",
    "ROD", "RED", "BED", "BAD", "MAD", "SAD", "LAD", "LED", "LID", "LIP",
    "TIP", "TOP", "HOP", "MOP", "POP", "PUB", "RUB", "RIB", "RIG", "PIG"
  )

  val FIVE_LETTER_WORDS: Set<String> = setOf(
    "STONE", "SHONE", "SHINE", "CHINE", "CHINK", "CLINK", "CLICK", "CLOCK", "BLOCK",
    "BLACK", "BLANK", "PLANK", "PLANT", "PRINT", "PRIDE", "BRIDE", "BRAVE", "GRAVE",
    "GRACE", "TRACK", "TRACE", "TRADE", "TRAIN", "DRAIN", "DRAWN", "BRAWN", "BROWN",
    "CROWN", "CLOWN", "CLOUD", "PROUD", "ROUND", "BOUND", "SOUND", "SPEND", "SPEED",
    "STEED", "STEEL", "STILL", "SPILL", "SKILL", "SKULL", "STULL", "SMALL", "SMELL",
    "SPELL", "SHELL", "SHARK", "SHARP", "SHARE", "SCARE", "SCORE", "SPORE", "SPORT",
    "SHORT", "SHIRT", "SHIFT", "SWIFT", "SWEET", "SWEAT", "WHEAT", "CHEAT", "CHEST"
  )

  // Curated interesting classic puzzles with known solvable ladders
  data class LadderPuzzle(
    val start: String,
    val target: String,
    val optimalSteps: Int,
    val description: String
  )

  val CLASSIC_PUZZLES = listOf(
    LadderPuzzle("COLD", "WARM", 4, "A brisk winter thaw"),
    LadderPuzzle("LEAD", "GOLD", 3, "The alchemist's grand quest"),
    LadderPuzzle("HEAD", "TAIL", 5, "From start to finish"),
    LadderPuzzle("WORK", "PLAY", 6, "A scholar's recess"),
    LadderPuzzle("FIRE", "COLD", 4, "Extinguish the blaze"),
    LadderPuzzle("CAT", "DOG", 3, "Feline to canine"),
    LadderPuzzle("DARK", "LITE", 4, "Let there be light"),
    LadderPuzzle("LUCK", "FAME", 4, "A gambler's ascent"),
    LadderPuzzle("SHIP", "DOCK", 4, "Safe arrival at port"),
    LadderPuzzle("ROPE", "KNOT", 5, "Binding the strands")
  )

  fun getAllWordsForLength(length: Int): Set<String> {
    return when (length) {
      3 -> THREE_LETTER_WORDS
      4 -> FOUR_LETTER_WORDS
      5 -> FIVE_LETTER_WORDS
      else -> FOUR_LETTER_WORDS
    }
  }

  fun isValidWord(word: String): Boolean {
    val upper = word.uppercase()
    return when (upper.length) {
      3 -> THREE_LETTER_WORDS.contains(upper)
      4 -> FOUR_LETTER_WORDS.contains(upper)
      5 -> FIVE_LETTER_WORDS.contains(upper)
      else -> false
    }
  }
}

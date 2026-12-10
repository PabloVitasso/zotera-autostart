package net.sumitm.zotiera.service

/** Read the saved selection at the point where it can be applied. */
internal suspend fun reconcileSavedMembership(
    readSaved: suspend () -> Set<Long>,
    joined: Set<Long>,
    join: (Long) -> Unit,
    leave: suspend (Long) -> Unit,
): Boolean {
    val saved = readSaved()
    if (saved.isEmpty()) return false

    // Join additions first so replacing the last network does not stop the service.
    for (id in saved - joined) join(id)
    for (id in joined - saved) leave(id)
    return true
}

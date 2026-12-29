"""Chapter "Contracts": one quest per character contract. The book cannot give a contract: shift + right-click the character does; the quest completes when it is handed in."""
from spec_qlib import T

import contracts

def build(reg):
    c = reg.chapter("contracts", "journey", "Contracts", "minecraft:writable_book", "Shift + right-click a character to take their contract.")
    for n, (cid, title, quote, task) in enumerate(contracts.table()):
        who = cid.replace("_", " ").title()
        c.q(cid, title, (n % 6, n // 6), "minecraft:writable_book", "side", who, "Shift + right-click %s to take this contract: %s." % (who, task), tasks=[T.adv("arc/contract_" + cid)])

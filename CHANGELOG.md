# Changelog

Every release of Zap of Nakamoto, newest first ([Keep a Changelog](https://keepachangelog.com/),
[Semantic Versioning](https://semver.org/)). zsp shows the section of the released version as its release notes in
Zapstore; the update workflow adds a section for each new White Wallet version.

Zap of Nakamoto is a beta until 1.0.0: any release may change how the app works or break what it did before. Use it
only to try it out, with tiny amounts you could lose.

## [Unreleased]

## [0.9.0]

Based on White Wallet v0.12.0.

### Added

- A comment on a zap you hand out, such as who it's for: type it on the zap's page, right under the zap, when you
  hand it out or any time later. It saves by itself and shows on the zap's History entry and on its row in the Zaps
  tab, and it stays after the zap is claimed, by its recipient or by you. Only you see it: it is never part of the
  link, and the recovery phrase doesn't bring it back.

### Changed

- A text field the app opens for you, such as the comment's, starts with the cursor at the end of its text, so typing
  goes on from there.

### Removed

- "Auto-renew zaps to your address", the switch under Zap settings. Your recovery phrase backs those zaps up like any
  other, and moving them to fresh keys hid nothing from the mint. They are now ordinary zaps: "Keep only one zap"
  combines them with the rest, "Manual" leaves them as they are. Renewing a zap by hand stays.

## [0.8.0]

Based on White Wallet v0.11.0.

### Added

- One Mints page: your home mint is a card on top, in Zap's colours, with your money there and "Change home mint";
  your other mints follow as quieter cards. Settings and your account's page both lead there ("Home mint: …"). Each
  mint has one page, with a Trusted switch that says what trust means: zaps from a trusted mint carry a check.
- Adding a mint, a Lightning address or an account, and a scan for zaps that got through, end on a success screen
  with the smiling zap; it celebrates when money was found, and for every new address.
- Setting Zap up ends on "Your wallet is ready", with your new address to copy or share, and the zap celebrates.
  Before, a setup without an address opened the wallet without a word.
- The Zaps tab follows White Wallet's new notes view: each mint's zaps are a fan of small spark cards, swiped
  between mints; a tap opens the mint's zaps, and the front zap's amount shrinks to fit. A zap whose amount its mint
  certified carries a gold foil band along its bottom edge, on its card, its tile and in the fan; on paper the band is
  drawn in ink. "Show" on the
  needs-attention card lists what needs you, by mint. A handed-out zap its mint doesn't know is turned over like
  the other handed-out zaps and names its mint; a zap its mint doesn't know is a muted tile, without the band.
- Each mint has a mark of its own beside its name, where mints are listed or picked and above its zaps: a small
  seal taken from its host, the same on every phone. The part of a mint's host that was registered is bolder
  ("mint.**example**.com"), so a host that only looks like another stands out. The zaps stay spark for every mint,
  with a bigger bolt on the right over the mint's seal, tone on tone, on the card and in the fan; the amount is
  always whole, at any font size: it shrinks, then the mark makes room or moves away, and only then does it take
  more lines, broken between digit groups. A claimed zap's seal fades with the card. The large card takes the width
  it is given.
- Every money moment ends on the success screen when it worked, else on a result screen that says what didn't
  happen ("Not paid", "Not moved", "Not handed out", "Not received"), with Done and, where it helps, Try again:
  claiming a zap (also one you handed out, from its QR code's page), a payment, moving money to another account, mint
  or home, a new home mint, using a mint's new signing key, and a finished backup. A refused claim says in plain words
  what happened, with the mint's own words below.
- A zap's main button is "Hand out", with what it does right under it. A handed-out zap is never "taken back": the
  action is "Claim it yourself" everywhere. One situation has one wording on every screen: Done ends, Try again
  retries, Check again asks again.
- A zap waiting for its recipient can be shown as `lnurlw://` or as `LNURL`, for wallets that read only LNURL1
  links; the QR code, Share, Copy and Print follow. A `lnurlw://` or `lnurlp://` link that another wallet wrapped in
  an LNURL1 is read too.
- Settings → Wallets marks the wallet in use with a check.

### Changed

- A new font, Inter, for everything: the name, your balance, headlines and all text. It has its own bitcoin sign and
  Cyrillic letters, and every zero is slashed, so a 0 is never read as an O. The balance and headlines are a little
  heavier, and buttons and titles are heavier than plain text as they were meant to be. Unbounded and Figtree are
  gone, and the app is about 280 KB smaller.
- Shorter alerts on the wallet tab: a changed signing key, zaps a mint doesn't know or a mint not answering is a
  title, one line of what it means, and "Show", which opens the Zaps tab's page of what needs you. The Zaps tab's
  card shows the most important one, the others counted. The backup, add-mint and scan cards are one sentence.
- Your Lightning address is checked with its mint when Receive shows it, at most once a day, and no longer on every
  refresh: each check tells the mint that this phone holds the name. If it doesn't reach your wallet anymore,
  Receive says so, with "Fix".
- Moving zaps from other mints to your home mint can be turned off: Zap settings → "Move everything to …", per
  account. It stays on until you turn it off.
- The Zaps tab starts with your balance: the zap above it is gone. An empty tab still shows it, above the hint.
- The Zaps tab's balance is as large as the Wallet tab's.
- The messages at the bottom of the screen can be swiped away.
- Zap stays quick as you use it: zaps, payments and received zaps are read by what a screen needs instead of
  everything ever kept, keys are worked out about twice as fast, and the wallet's work no longer runs on the main
  thread. A scan of 30 zaps took about half as long.
- The app is about 3.7 MB smaller: it no longer carries libraries for 32-bit x86, which nothing with Android 13 or
  later runs. Phones and emulators are as before.
- A button at work keeps its label and its look; a small spinner shows beside the label only if the work takes more
  than a moment.
- Receive finds a payment to your Lightning address sooner: it looks there at once, then every 5 seconds.
- A mint that shows no signing key is refused before anything is added, with "Check again". A mint picked from the
  list is asked right away, so one that isn't answering says so before "Next".
- What went wrong is said in your language, never in the app's or the phone's English. A mint's own words stay
  its own: "Message from the mint: “…”".
- A zap received as a link and not claimed yet is calm while it only waits: one line under the balance, and its row
  says what it waits for (you being back online, its mint answering, the next refresh).
- Choosing a home mint when the account has none is "Choose home mint", and no mint is picked for you. Receive no
  longer shows the QR code, Copy or Share for an address that doesn't reach your wallet any more. Moving money leaves
  out a mint whose signing key doesn't match, and says so.
- A zap you received that its mint calls spent or being paid out is spent for good and never tried again. A zap of
  yours whose payment failed is renewed on a fresh key by the next refresh, for free.
- With large text, a list row no longer splits its words, and the buttons of the success screens stay at the bottom.

### Fixed

- The "Details" button on the messages at the bottom of the screen was barely visible, light and dark: the messages are
  now ink with a spark button in light, paper with an ink button in dark.
- Move money could say "Not moved … (already moved)" after it had moved the money. Nothing was moved twice.
- Moving money between mints showed one fee in the preview and another in the result, once even a fee below zero.
  Both agree now, and a move that costs nothing says so.
- A mint that refused to renew the zaps of a failed payment was asked again on every refresh, without end. It is now
  left alone for an hour; the zaps stay in your balance meanwhile.
- A zap someone else claimed, or another phone with your phrase spent, after it was checked is set aside at once
  instead of being tried again and again.
- Send checks a pay link or Lightning address scanned while offline again once you're back online.
- Invoice QR codes are less dense.
- A zap handed out while offline that its mint doesn't know no longer gets stuck: it is set aside and can be archived,
  and "Claim it yourself" claims it as soon as its mint knows it again. The archive keeps handed-out zaps apart and no
  longer says they come back into your balance by themselves.
- Claiming a handed-out zap yourself no longer says "Couldn't connect" when its mint answered: a refusal says so, with
  the mint's own words.

## [0.7.0]

Based on White Wallet v0.10.0.

### Added

- Sending and receiving on a mint you pick. With bitcoin on more than one mint, tap a mint on Home for Send, Receive
  and Details; its page has Send and Receive too. Receive says which mint it receives on, Send and "Send as a zap"
  which mint pays, each with "Change". The choice is for that one payment: left alone, Zap still receives on your
  home mint and pays as before.
- A mint that doesn't answer is told before you find out by paying: Home shows a card naming it and what that stops,
  with "Check again", and its row says "Not answering"; several mints share one card. Payments go around it.
- Zaps a mint doesn't know can be archived, so Home's warning about them ends: "Archive" on the zap, or on several
  such zaps selected under Zaps. Archived zaps stay out of your balance and Zap still asks about them once a day; one
  the mint knows again is back. Zaps → Archive lists them, to check again or remove for good ("Scan for zaps" finds
  one again should the mint ever know it).

### Changed

- Updating is faster: Zap asks your mints at the same time, and each one for several keys at once.
- "Scan for zaps" also checks the zaps you already hold on each mint, counting them as it goes ("Checking zap 3 of
  10…"): a zap another phone with your recovery phrase spent leaves your balance. Your recovery phrase is meant for
  one phone at a time; Zap only finds what another phone did when you scan.
- A mint whose signing key no longer matches gets none of your wallet's keys while updating; it is asked for its key
  on each update and used again once it matches.
- Empty screens say what shows up there and offer the way forward: the empty history and zaps lead to Receive, a
  screen without a mint to adding one.
- Being offline is told as it happens, before you try what needs a connection, and the wallet updates by itself
  once you're back. A zap you shared and open again offline says you're offline, not that the mint isn't answering.

### Removed

- The older version of the LNURLcash protocol (LUD-25/26 draft `2f17578`) and the keys zaps used before 0.5.0: since
  0.5.0 they moved to the new keys by themselves, and this version no longer finds or moves them. If bitcoin is
  missing, open your recovery phrase once in 0.6.0, then use "Scan for zaps". Updated users see this once under
  "What's new", in Zap's words and version numbers.

### Fixed

- Checking your zaps asked a mint whose signing key no longer matches about them, and its answer that a zap was
  already in use took it out of your balance. Zap now compares the key first and leaves the zaps on such a mint as
  they are.
- A payment or zap waiting for an answer from a mint whose signing key no longer matches could be settled by that
  mint's answer. It now keeps waiting until the key matches again or you accept the new key on the mint's details.
- "Scan for zaps" stopped with an error when a mint whose signing key changed held one of your zaps. That mint is now
  listed as one the scan didn't get through, and the other mints are scanned.
- A mint whose signing key no longer matches the one your wallet knows could still make invoices, so a payment
  became bitcoin you couldn't spend there. Zap now checks the key when Receive opens and says so before you try,
  with the way to the mint's details. Payments pass over such a mint and use another one. Home knows from the start:
  the bitcoin there stays in your balance, and a line under it says how much can't be spent right now.
- A payment answered "busy, try again now" could reach the mint twice, so an invoice could be paid twice. Every
  request now reaches a mint at most once.
- An error page from something in front of a mint (a proxy's) counted as the mint's answer: a payment could show as
  failed while the mint was still paying it, a zap could be marked spent, and checking your Lightning address could
  call it yours. Only the mint's own answer counts now; anything else waits and is settled by asking the mint.
- A mint's refusal that only mentioned "spent" or "unknown" counted as a fact, so a zap you received could lose its
  link for good. Only a mint that says a zap is already in use ends it now; Claim says when a mint doesn't accept a
  zap right now, with the mint's answer.
- A mint on the next version of the protocol answers 0 for a zap it has just paid out, which looked like a failed
  payment and brought the zap back into your balance. Zap now reads it as spent or being paid, and settles the
  payment through the mint.
- The app could close while adding a mint after a dropped connection.
- A home mint removed under Settings → Mints came back at once. Removing a mint while Zap was updating did nothing
  visible; it now shows that it is working and goes through even if you leave the page.
- Links to a host that only looked like your phone's own address were fetched without encryption.

## [0.6.0]

Based on White Wallet v0.9.0.

### Added

- Withdraw links of other services (vouchers, ATMs, faucets: `lnurlw://`, or an `LNURL1…` that is one) open in Claim,
  also from other apps, and are received into your home mint over Lightning: one confirm, which says what the link
  pays and what arrives after the mint's fee.
- Mints that publish no signing key are never added, and a zap from one is received into your home mint over
  Lightning once you agree to the fee; if that payment fails, it waits under received zaps to be tried again.
- An archive for received zaps your wallet no longer tries (Zaps → "Archived"): a link goes there a week after its
  claim first failed, or when you archive it. From there it can be tried again, or removed for good after a warning
  that your recovery phrase can't bring it back.
- Zapstore shows Zap's icon: the APK now carries it as PNGs too.
- A link from another app that the wallet can't use says so on the main screen, where before nothing happened.
- Links in capitals (`LIGHTNING:`, `LNURLW:`, `LNURLP:`), as QR codes write them, open the app too.

### Changed

- The main screen shows your balance per mint once some of it is outside your home mint, as one payment is made from
  one mint's money. Send says how much one payment can be when that is less than your balance.
- The main screen says what your zaps shared as links and not claimed yet are worth, under the balance.
- The card about zaps a mint doesn't know answers "Check again", says when the mint was last asked, and "Show zaps"
  opens the Zaps tab.
- An `LNURL1…` link first shows "Opening link" while its service says what it is.
- A mint whose signing key doesn't match the one your wallet knows (another key, or none at all) says so in those
  words, everywhere it comes up.
- The success screens say "Zapped!" and "You got zapped!" again (German "Gezappt!" and "Du wurdest gezappt!"), where
  they said "Sent!" and "Bitcoin arrived!": what arrives is a zap, and it is in the Zaps tab.

### Fixed

- A mint whose signing key doesn't match stopped the whole refresh when a payment to one of its addresses came in.
  Now only that mint waits.
- Paying, sharing a zap, splitting, combining, renewing and moving zaps said "couldn't connect" at a mint whose
  signing key doesn't match; they now say the key doesn't match.

## [0.5.0]

Based on White Wallet v0.8.1.

### Added

- The newer version of the LNURLcash protocol (LUD-25/26): your wallet asks each mint which version it speaks. New
  zaps use new keys. Zaps and addresses from before move to them by themselves on a refresh, for free, and a mint
  upgraded later is noticed. A restore finds both.
- Address fees: a mint may charge for an address. Setup shows the fee and lets you reserve the name, pay later or go
  on without one. A reserved name is on the addresses screen until it is paid or runs out.
- Payments to someone on the same mint are free, with nothing pending.
- Settings → Wallets: your wallet's page, with its name, recovery phrase, mints and account. Both can be renamed.
- "Scan for zaps" on the wallet's page looks through everything your recovery phrase holds at each of your mints
  again, as a restore does, and adds what it finds. Each mint says when it was last scanned, and the main screen says
  so when a scan didn't get through.
- A zap you get as a link is kept from the moment you claim it, so a bad connection no longer loses it: your wallet
  goes on trying by itself.
- A zap on a mint that now signs with another key than the one your wallet knows can be kept until you decide about
  the key.
- Zaps whose link carries a script can be claimed.
- A whole zap can be handed out without a connection (Zaps → Share as QR).
- A shared zap's screen says when its mint last answered for it.

### Changed

- Simpler setup: create a wallet or restore one with its recovery phrase, nothing else on the first screen. Then your
  mint: see its fees and limits before you add it; a restored wallet shows what it finds there. Then your Lightning
  address on it, which a restore gets back by itself where it can, and which you can always skip. If the app closes
  during setup, it goes on where you were.
- The main screen is quieter: "Scan a QR code" is an icon in the top bar, and one scanner does for both: a zap
  scanned under Send opens Claim, and an invoice or address scanned under Claim opens Send.
- Your own shared zap, scanned or pasted on Claim, is not claimed: the screen says you shared it and offers to take
  it back.
- A page that takes more than a moment to load says so, and no screen shows something else first.
- Settings has no search any more.
- Zaps are kept as they arrive: the zap strategy starts on "Manual", and "Keep only one zap" is a choice
  under Zap settings. Wallets that never picked one switch too, so their zaps are no longer combined on their own.
- A sent zap found spent no longer claims the recipient took it: usually they did, but another device with the same
  recovery phrase may have.
- The watch-only key moved from the mint's page to each address: a key only ever shows what was paid to its own
  address.

### Fixed

- Looking at a zap's link no longer sends its secret to the mint; it only goes out when you claim it.
- A claim that never reached the mint is tried again, instead of ending as failed.
- A refused payment says why: an invoice of your own mint, one already used, or else the mint's own words. A bare
  invoice whose payment failed no longer offers "Try again", which a mint always refuses.
- After a restore, new payments to your address were only found once its name was entered again.
- A payment, a move or a combine of more than 100 zaps was refused by the mint. They now go through 10 at a time.
- Adding a mint finds the bitcoin you already have there, as a restore does, and payments to your addresses there
  keep arriving.

## [0.4.0]

Based on White Wallet v0.6.3. From here on the version is the app's own (semver), no longer White Wallet's.

### Added

- Setup and restore let you use another mint: mint.lnurlcash.com stays preselected, "Custom…" takes the address of
  any other.
- Setup lets you continue without a Lightning address: you receive by invoice and can pick an address later in
  Settings.
- Settings → Lightning addresses can add an address on another mint, with the same recovery phrase.
- Settings → Mints shows your mint and any other the wallet knows; on Claim, which mint a zap is on and whether you
  trust it.
- A Zaps tab next to Wallet and History lists your zaps one by one, each on a small spark tile (dashed while it is
  being paid), the ones you handed out under their own heading, on a turned-over tile, ink with a spark bolt, saying
  they wait to be claimed, and the mark above the total, waiting while a zap is out, curious when there are none. Tap
  one for its card and what you can do with it. In English and German.
- The wallet says what it did to your zaps by itself, and what that did to your balance ("Combined 2 zaps into one
  of ₿63. You got ₿1 in fees back.").
- While the wallet works on your zaps, the mark takes the place of the balance and says what it does ("Checking zap
  3 of 5…"), instead of figures about to change.
- An empty wallet shows a bigger mark and says how to get your first bitcoin.
- A zap your mint no longer knows (a mint that lost its records, or misbehaves) no longer stops the wallet: it is set
  aside, out of your balance, and the wallet asks the mint again by itself. The wallet shows a warning with "Check
  again", and once the mint knows the zap again, it is back in your balance.

### Changed

- A note you hand out is a zap: "Send as a zap", "Claim a zap", "Sent a zap", in English and German. What you hold
  is bitcoin, so Settings and the mint pages say "your bitcoin" where they said "your notes". The success screens
  say "Sent!" and "Bitcoin arrived!", waiting for a payment says "Waiting for the payment…", so "zap" means one thing.
- A zap is claimed, never redeemed: its page, the Zaps tab and History say "Not claimed yet" and "Claimed", and the
  zap's page says the recipient has the bitcoin, or that the bitcoin is back in your balance.
- A zap is a spark card: the mark, the amount and, on a handed-out zap's page,
  "Scan to claim" above its QR code. The card says where it stands: waiting to be claimed; claimed, a dashed
  outline once the money left, the mark rising out of the card when it happens; back in your wallet, a solid one.
  Claim shows the same card, "Ready to claim". On paper it is an ink outline. The QR code stays covered until you
  tap, behind a gold cover, and is covered again when you leave the app. In English and German.
- While nothing happens, the mark on the wallet floats gently up and down and now and then glances aside, and
  sometimes blinks twice (not with reduced motion).
- History has no filters any more: the "Note maintenance" chip is gone, and so are the entries it showed, which
  never changed your balance.
- The beta notice at setup and in About says what beta means here: until 1.0.0, updates may change how the app
  works, and only tiny amounts belong in it.

### Fixed

- Splitting, renewing or receiving no longer fails with "already in use", as it could after a payment you asked for
  by invoice never came.
- Restoring from your recovery phrase no longer ends with an empty wallet when the mint refuses to look a zap up: it
  says the mint can't be used instead.

## [0.3.0]

Based on White Wallet v0.3.0.

### Added

- The app says that it is a beta: a badge beside its name at setup and on the wallet, and a sentence on what that
  means at setup and in About.

## [0.2.0]

Based on White Wallet v0.2.0.

### Added

- A new look: the Spark design, a mark that comes to life, and a new slogan.
- An animation when a payment comes in, and a celebration when one goes out.
- Setup spells out the whole Lightning Address below the name.
- History shows an icon for each kind of entry, marks what the wallet did by itself, and shows fees the Lightning
  service pays back.
- A Lightning service that presents a different signing key can be used again after a warning.

### Fixed

- Lightning Addresses on other services whose invoices carry no or another description hash can be paid.
- Nothing is paid through a Lightning service that presents a different signing key than the one remembered.
- Money in a payment whose answer never came back is out of the balance until the service has settled it.
- A note handed out as a link shows as taken in History once it is claimed.
- A dropped payment to a user on the same service is no longer shown as paid.

## [0.1.0]

First release, based on White Wallet v0.1.0.

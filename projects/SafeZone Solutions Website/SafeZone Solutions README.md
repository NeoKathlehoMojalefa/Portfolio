# SafeZone Solutions — Responsive Business Website

## The business problem SafeZone Solutions solves

South African neighbourhoods, especially in Gauteng, are dealing with
four separate problems at once: rising theft and crime, rolling
blackouts from load shedding, unreliable municipal water supply, and
no coordinated way for a community to respond to any of it together.
Today, solving all four usually means hiring four different providers
— an alarm company, a solar installer, a water-tank supplier, and
informally organising a neighbourhood watch — and hoping they
somehow work together. That's expensive, hard to coordinate, and
leaves gaps exactly where a household is most exposed (e.g. an alarm
system that goes dead the moment the power fails).

SafeZone Solutions exists to remove that fragmentation: one provider,
three simple tiers (Basic Guardian, Community Shield, Total
Protection), covering security, backup power, water storage, and
community-wide crime response under a single monthly plan and a
single point of contact. The business's core value proposition is
consolidation and coordination — the same reason a homeowner would
rather have one contractor manage a renovation than hire five
separate tradespeople themselves.

## What problem the website solves for the business

A service business like this lives or dies on trust built before any
money changes hands, and for most prospective customers, the website
*is* the salesperson — it's the only interaction they have with the
business before deciding whether to even request a quote. That puts a
specific set of jobs on the site that have nothing to do with how nice
it looks:

- **Explain a genuinely complex offer simply.** Four problem areas,
  three pricing tiers, and dozens of individual features is too much to
  explain over a phone call before someone's even interested. The site
  has to make that comparison legible at a glance — which is exactly
  what the grouped, tiered comparison table on `services.html` does,
  rather than making a visitor phone in just to find out what's
  included.
- **Build credibility before asking for money.** A security company
  asking someone to trust it with their home's safety needs to prove
  it's real, established, and credible — not just claim to be. The
  About page's founding story, named leadership team, PSiRA
  (Private Security Industry Regulatory Authority) registration link,
  and concrete stats (households protected, response times) exist to
  answer "can I actually trust these people" before a visitor ever
  reaches the contact form.
- **Capture a usable lead, not just an enquiry.** If the contact form
  only asked for a name and message, every single enquiry would need a
  follow-up call just to find out what suburb they're in and which
  package they're interested in — costing the business time and losing
  momentum with the customer. The 8-field form captures area, package
  interest, and primary concern up front, so the first phone call back
  is a real conversation, not another intake form.
- **Stay open 24/7 without staffing it.** Someone deciding they want a
  security assessment at 9pm shouldn't have to wait until office hours
  to take the first step. The site (and its FAQ section) answers the
  most common questions and takes the enquiry immediately, so the
  business never loses a lead just because it arrived outside office
  hours.
- **Work on the same phone the target customer already owns.** The
  target buyer is a homeowner in a South African suburb browsing on a
  mid-range Android phone, not a desktop. A site that's slow, broken,
  or hard to tap through on mobile actively loses the business
  customers before they even reach the offer — which is why the whole
  layout is responsive by default rather than as an afterthought.

In short: the website's job for this business isn't to look
impressive, it's to do the unpaid work of a sales team — explain,
reassure, and qualify — every hour of every day, for every visitor,
consistently.

## Why I built this

A brochure website has one job that sounds simple and isn't: turn a
stranger who lands on any page, in any order, on any device, into
someone who trusts the business enough to fill in a form. That means
the site has to look and behave the same no matter which page someone
starts on, has to work whether they're on a phone in Mamelodi or a
desktop in an office, has to make it obvious what to do next, and has
to actually collect a usable enquiry instead of a broken form
submission that goes nowhere.

I built this project — a four-page site for a fictional South African
community-safety company, SafeZone Solutions — to solve that problem
properly, not just to tick off "make an HTML page" as an assignment
requirement. Every page shares one real header, footer, and navigation
component instead of four disconnected files that happen to look
similar; the contact page is a genuinely working form with validation,
not a static mock-up; and the whole thing is wired into a proper build
pipeline instead of being a folder of files you open directly in a
browser.

## What problem each part solves

### Multi-page structure with a consistent shell — "one site, not four accidents"

**The problem:** the moment a site has more than one page, there's a
new failure mode that a single-page project never has to deal with:
pages drifting apart. Copy-paste a header onto four pages and, a week
later, fix a typo or add a nav link on one of them, and now you have
three pages with the old header and one with the new one — a visitor
bouncing between pages sees a different, slightly broken site each
time.

**How I solved it:** `index.html`, `services.html`, `About.html`, and
`contact.html` all share the identical header, navigation, and footer
markup, each with the correct `class="active"` marker on the current
page's nav link. Because the structure is identical everywhere, "does
this look like the same website?" is true by construction, not by
remembering to update four files in sync.

**Where:** the `<header class="site-header">` and `<footer>` blocks in
every page.

### External vs. embedded CSS — "site-wide rules in one place, page-specific rules where they're used"

**The problem:** a real site needs two different kinds of styling, and
mixing them up creates its own bugs. Site-wide rules (colours,
typography, the header/footer layout) belong in exactly one place —
duplicate them per page and a rebrand means editing every file. But a
one-off rule that only matters on a single page (a FAQ accordion's
open/closed state, a "MOST POPULAR" ribbon on one pricing card)
doesn't belong cluttering up the global stylesheet either.

**How I solved it:** `css/style.css` is linked on every page and holds
everything shared — the header, footer, buttons, colour variables. Each
page also carries its own `<style>` block for rules that only apply
there: the FAQ accordion and radio-button styling on `contact.html`,
the pricing-table ribbon and process-step counters on `services.html`.
Nothing shared is duplicated, and nothing page-specific leaks into the
global sheet.

**Where:** `css/style.css` (external, shared) and the `<style>` block
in each individual `.html` file (embedded, page-specific).

### The contact form — "collect a usable enquiry, not a shot in the dark"

**The problem:** a contact form that only asks for a name and a
message forces the business to phone back and ask five more questions
before they can even quote. A visitor who's already decided to reach
out shouldn't have to go through that back-and-forth, and a form with
no validation will happily "submit" with a missing phone number or an
unchecked consent box, leaving the business with an enquiry it can't
legally act on or a lead it can't reach.

**How I solved it:** the form on `contact.html` collects everything
the business actually needs up front — name, email, phone, area
(so response teams know if they even cover it), package interest,
primary concern, free-text context, and explicit consent — using eight
different input types (text, email, tel, select, radio, textarea,
checkbox, button). `submitForm()` in the inline script checks every
required field and the consent box before showing a success state, so
an incomplete or non-consenting submission is caught and explained
immediately instead of silently vanishing.

**Where:** the `<div class="contact-form">` markup and `submitForm()`
in `contact.html`.

### Interactive FAQ and services comparison table — "let people answer their own questions"

**The problem:** pricing and service pages either overwhelm a visitor
with everything at once, or hide so much detail that people leave
still unsure which package fits them. Common questions (how long does
installation take, do you cover my area) shouldn't force a phone call
just to get answered.

**How I solved it:** `services.html` lays out every package
feature-by-feature in one comparison table, grouped by category
(security, power, water, crime response) so a visitor can scan straight
to the row they care about. `contact.html` pairs that with a FAQ
accordion — `toggleFaq()` opens one answer at a time — so the detail
is available on demand instead of shown all at once or hidden away
entirely.

**Where:** the `.services-table` in `services.html`; `.faq-item` /
`toggleFaq()` in `contact.html`.

### Animated inline SVG logo — "a live brand mark without an extra image request"

**The problem:** an animated logo usually means shipping a GIF or video
file — extra weight, an extra network request, and a fixed frame rate
that can't adapt to the page around it.

**How I solved it:** the shield logo is inline SVG with a native SMIL
`<animate>` element pulsing its stroke opacity continuously, plus a
one-shot dash animation drawing the checkmark in on page load. It's
part of the HTML itself — no image file, no extra request, and it
inherits the surrounding page's colours if I ever need it to.

**Where:** the `<svg class="logo-shield">` block, repeated identically
in the header of every page.

### Build pipeline (Webpack) — "the same project, two different jobs"

**The problem:** what a site needs while you're actively building it
(instant reload on save, readable source maps for debugging) is close
to the opposite of what it needs once it ships (minified, cache-friendly,
every static asset copied to the right place, nothing left in
development mode). Hand-editing settings every time you switch between
"working on it" and "shipping it" is exactly the kind of manual step
that eventually gets forgotten.

**How I solved it:** `webpack.common.js` holds the shared entry/output
config. `webpack.config.dev.js` merges in hot reload, live reload, and
inline source maps for fast local iteration. `webpack.config.prod.js`
merges in `HtmlWebpackPlugin` (to generate the final HTML around the
bundled JS) and `CopyWebpackPlugin` (to carry over `favicon.ico`,
`icon.png`, `icon.svg`, `robots.txt`, `404.html`, and
`site.webmanifest` untouched). Running `npm start` or `npm run build`
gets you the right one without touching any config by hand.

**Where:** `webpack.common.js`, `webpack.config.dev.js`,
`webpack.config.prod.js`, and the `scripts` block in `package.json`.

### SEO, accessibility, and the "unhappy path" — "handle the visitor who isn't on the happy path"

**The problem:** most of a site's traffic and trust isn't built on the
page someone meant to land on — it's built on what happens when a
search engine indexes it, a screen reader user navigates it, or
someone follows a broken or outdated link.

**How I solved it:** every page carries a real `<meta name="description">`
and `<meta name="keywords">` for search engines, `robots.txt` explicitly
allows crawling, `nav` elements carry `aria-label="Main navigation"`
for assistive tech, external links use `rel="noopener noreferrer"` for
security, and a dedicated `404.html` (padded past 512 bytes for older
IE versions, per the comment left in the file) gives a broken link
somewhere to land instead of a blank error page.

**Where:** the `<meta>` tags in every page's `<head>`, `robots.txt`,
`404.html`, and the `aria-label` attributes on each `<nav>`.

### Put together

None of these are separate problems — they're all facets of the same
question: can a visitor land on any page of this site, in any order,
on any device, and come away with a consistent, trustworthy experience
that ends in a usable enquiry? That's the actual problem this project
solves, not "can I write four HTML pages."

## Project layout

```
safezone-solutions/
├── index.html            Home page — hero, stats bar, problems grid
├── services.html         Package comparison table + process steps
├── About.html            Company story, team, mission
├── contact.html          8-element contact form + FAQ accordion
├── 404.html              Custom not-found page
├── css/
│   └── style.css         Shared, site-wide styles
├── js/
│   └── app.js            Webpack entry point
├── icon.svg / icon.png / favicon.ico   Site icons
├── site.webmanifest      Web app manifest
├── robots.txt            Crawl rules
├── webpack.common.js     Shared Webpack config
├── webpack.config.dev.js     Dev config (hot reload, source maps)
├── webpack.config.prod.js    Prod config (HTML + asset copying)
├── package.json          npm scripts and dependencies
└── LICENSE.txt           HTML5 Boilerplate licence
```

## Setup

### 1. Install dependencies
```
npm install
```

### 2. Run in development (hot reload)
```
npm start
```
Opens the site in your browser and reloads automatically on save.

### 3. Build for production
```
npm run build
```
Outputs a production-ready bundle to `dist/`, with all static assets
(icons, `robots.txt`, `404.html`, `site.webmanifest`) copied across
automatically.

## Try this (a walkthrough worth actually running)

1. Open `contact.html` and click **Submit Assessment Request** with the
   form empty — it's rejected with a clear message instead of silently
   failing.
2. Fill in all required fields but leave the consent checkbox unticked
   — same result, different message.
3. Fill in everything and tick consent — a success message appears and
   the form visually disables itself.
4. Click through the FAQ questions on the same page — only one answer
   stays open at a time.
5. Visit `services.html` and scan the comparison table — note the
   "MOST POPULAR" ribbon on Community Shield and the colour-coded
   ticks/crosses per feature.
6. Try a broken URL on the deployed site — `404.html` catches it
   instead of a blank browser error.

## A few honest limitations (and what I'd fix next)

- The contact form's validation and "submission" are entirely
  client-side — nothing is actually sent to a server or stored
  anywhere yet. The natural next step is wiring `submitForm()` to a
  real backend endpoint (or a form service) so enquiries actually
  reach someone.
- There's no CSS framework or design system formalised beyond CSS
  custom properties (`var(--mid)`, `var(--gold)`, etc.) — extracting
  those into a documented style guide would make the site easier to
  extend consistently as more pages are added.
- Content (team bios, stats, pricing) is hard-coded directly into the
  HTML. If this were a real production site, that content would move
  into a CMS or a JSON/data file so non-developers could update it
  without touching markup.
- No automated tests or CI currently check that all four pages still
  render consistently after a change — a good next step given how much
  of this project's value is "does every page match."

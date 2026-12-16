# Crop research

These notes record the evidence and design decisions behind the first realism
pass. Keep the original estimates when balancing changes so we can tell why a
crop differs from its real counterpart. For current settings, follow the mapping
from [PlantVariety](../src/main/java/com/cavetale/mytems/farming/PlantVariety.java)
to [PlantRulePresets](../src/main/java/com/cavetale/mytems/farming/PlantRulePresets.java).

See the [balance review](farming-balance.md) for seasonal availability,
watering effort and simulated daily visits.

## Translating gardening advice into rules

- Count from planting to the first usable harvest. Prefer direct-sowing figures
  for seeds. Many catalogs start the clock at transplanting. Include nursery
  time when appropriate. For vegetatively propagated crops, start with the
  clove, seed potato or slip. Exclude curing and storage.
- Use one growth day per agricultural day. A growth day takes 20 real minutes
  under suitable conditions. A farming year spans a calendar month in UTC−11.
  Its twelve windows each last two or three real days. The two clocks run
  independently. A fall-planted crop can mature before spring.
- Assume an outdoor temperate Northern Hemisphere garden. One inclusive
  interval governs both planting and growth. The favorite climate extends it
  by one window at each end. The dates and climate labels below are design
  choices. Heat, frost, day length and soil temperature vary independently in
  real gardens.
- Water is the number of growth days covered by one drink. A weekly depth of
  water alone tells us little about frequency. Soil, root depth, temperature
  and growth stage matter. Use relative moisture sensitivity when sources
  give no schedule. [Utah State's comparison](https://extension.usu.edu/yardandgarden/research/water-recommendations-for-vegetables)
  informed these estimates. Rain can help. Unloaded catch-up covers at most
  72 growth days and can spend existing hydration plus one stored drink.
- Count harvest items per plant per picking. A whole root, bulb or head yields
  one item. Several tubers can share a plant. Treat crops harvested before
  their second-year flowering as annuals. Seasonal harvest limits include
  the first pick. Dormancy limits count returns to growth independently.

## Roots and tubers

All nine are single-harvest annuals in the game. The two day columns separate
the source estimate from the chosen growth time.

| Variety | Source days | Growth days | Water | Base window | Favorite | Yield |
| --- | ---: | ---: | ---: | --- | --- | ---: |
| [Cherry Belle Radish](https://vegvariety.cce.cornell.edu/main/detail.php?variety_id=1355) | 21–35 | 25 | 3 | Early Spring – Late Fall | Cool | 1 |
| [Red Garden Beet](https://extension.msstate.edu/lawn-and-garden/vegetable-gardens/beets) | 60–70 | 60 | 3 | Early Spring – High Fall | Cool | 1 |
| [Purple Carrot](https://vegvariety.cce.cornell.edu/main/detail.php?variety_id=3624) | 70 | 70 | 4 | Early Spring – High Fall | Cool | 1 |
| [Imperator Carrot](https://www.seedway.com/product/imperator-58-carrot-treated-seed/) | 75 | 75 | 4 | Early Spring – High Fall | Cool | 1 |
| [Hollow Crown Parsnip](https://vegvariety.cce.cornell.edu/main/detail.php?variety_id=1422) | 105 | 105 | 7 | Early Spring – Late Fall | Cool | 1 |
| [Sugar Beet](https://www.fao.org/4/s2022e/s2022e07.htm) | 160–230 | 180 | 7 | High Spring – Late Fall | Temperate | 1 |
| [Red Potato](https://extension.purdue.edu/foodlink/food.php?food=potato) | 50–70 | 70 | 3 | High Spring – High Summer | Temperate | 6–10 |
| [Russet Potato](https://extension.purdue.edu/foodlink/food.php?food=potato) | 90–120 | 120 | 3 | High Spring – Early Fall | Temperate | 6–10 |
| [Sweet Potato](https://extension.illinois.edu/blogs/good-growing/2026-04-17-how-sweet-it-growing-sweet-potatoes) | 100 | 100 | 7 | Late Spring – Early Fall | Hot | 3–5 |

**Radish and carrots.** Cherry Belle favors spring and fall. We allow summer
growth because the rules have one continuous interval. Heat can make radishes
[woody and pungent](https://extension.umd.edu/resource/growing-radishes-home-garden).
That could affect future quality scores. Purple Haze and Imperator 58 stand
in for the two carrot types. Both need moisture during establishment. Four
days is a compromise for the entire crop cycle.

**Parsnip.** Hollow Crown's cultivar figure takes precedence over the
[125 days Oregon State allows regionally](https://extension.oregonstate.edu/catalog/pub/em-9128-growing-vegetables-central-oregon).
Spring sowing and late fall harvest are typical. Frost improves flavor.
[Roots can stay in the ground through winter](https://extension.umn.edu/garden-and-home/yard-and-garden/gardening-in-minnesota/growing-carrots-and-parsnips).
A future rule could preserve mature crops for winter harvest without granting
active winter growth.

**Beets.** Shallow-rooted garden beets need even moisture. Sugar beets spend
a much longer season [accumulating sugar](https://corn.aae.wisc.edu/Crops/Sugarbeet.aspx).
Their [deep roots](https://www.uidaho.edu/-/media/uidaho-responsive/files/extension/topic/drought/irrigationmgmtsugarbeet.pdf)
justify a longer interval. If sugar processing is added, consider the value
of one mature beet after 60 hours of growth.

**Potatoes.** Use [Red Norland and Russet Burbank](https://extension.wvu.edu/lawn-gardening-pests/gardening/gardening-101/growing-potatoes-for-beginners)
as early and later examples. The ranges in the table are maturity classes.
[NDSU's stem and tuber counts](https://www.ag.ndsu.edu/potatoextension/documents/PreparingtoPlantPotatoes.pdf#page=21)
informed the yield range. More tubers often means smaller potatoes.
Sweet potatoes grow storage roots from slips and favor warmth. Beauregard
provides the timing. One large root and several smaller ones motivated the
yield estimate. Established plants tolerate dry spells.

## Leafy vegetables

Each harvest yields one item. Only cabbage regrows.

| Variety | Source days | Growth days | Water | Base window | Favorite |
| --- | ---: | ---: | ---: | --- | --- |
| [Romaine Lettuce](https://agrilifeextension.tamu.edu/wp-content/uploads/2025/01/VegetableVarieties2023_English.pdf#page=2) | 70 | 70 | 2 | Early Spring – High Fall | Cool |
| [Green Cabbage](https://ask.ifas.ufl.edu/publication/FY1569) | 85–110 | 100 | 4 | Early Spring – Late Fall | Cool |
| [King Richard Leek](https://www.johnnyseeds.com/vegetables/leeks/king-richard-organic-leek-seed-416G.59.html) | 95–105 | 100 | 7 | Early Spring – High Fall | Cool |

**Romaine.** Parris Island Cos represents a full head. Individual leaves
could be picked earlier. Reserve repeated picking for loose-leaf varieties.
[Colorado State](https://www.chhs.colostate.edu/fsi/food-articles/produce/romaine-lettuce/)
describes frequent irrigation during establishment. We keep that interval
through maturity. Summer heat can cause bolting.

**Cabbage.** Transplants need only 70–90 days. We use the seed estimate.
Even moisture helps avoid split heads. Leaving the outer leaves and stem
after cutting allows [smaller secondary heads](https://extension.illinois.edu/gardening/cabbage)
to form. We combine them into one additional item after 35 days. That
interval is a gameplay estimate. At age 65 of 100 the six-model plant
returns to model index 3.

**Leek.** Johnny's gives 75 days from transplant plus 20–30 for direct
sowing. King Richard handles frost but is a poor overwintering choice.
Utah State recommends a deep weekly soak. A winter leek cultivar would
fill a different niche.

## Bulb vegetables

Each planting produces one whole bulb with no regrowth.

| Variety | Source days | Growth days | Water | Base window | Favorite |
| --- | ---: | ---: | ---: | --- | --- |
| Yellow Onion | about 104–115 | 110 | 5 | Early Spring – Early Fall | Temperate |
| Silverskin Garlic | about 240–270 | 260 | 7 | High Fall – High Summer | Temperate |

**Onion.** Model a long-day yellow storage onion such as
[Patterson](https://www.johnnyseeds.com/featured/patterson-f1-onion-plants-3049.html)
or [Braddock](https://extension.psu.edu/onion-production). Their reported
104 and 107 days are cultivar benchmarks. Bulbing depends on day length,
which the season window approximates. Use the frequent end of
[Utah State's 5–10 day summer interval](https://extension.usu.edu/vegetableguide/onion/irrigation)
for shallow roots.

**Garlic.** [Texas A&M](https://agrilifeextension.tamu.edu/wp-content/uploads/2026/10/October-Garden-Newsletter.pdf#page=2)
estimates eight to nine months from fall planting. [Silverskin](https://garlicaustralia.asn.au/garlics/silverskin/)
matures late. This softneck group suits milder winters. A planted clove
establishes roots before winter and grows vigorously in spring. The
continuous window counts winter toward maturity. [Minnesota Extension](https://extension.umn.edu/garden-and-home/yard-and-garden/gardening-in-minnesota/growing-garlic)
recommends weekly watering and withholding water before harvest. The game
keeps one interval throughout. The item depicts a bulb. A future recipe
could separate it into planting cloves.

Both bulb crops benefit from drier conditions near maturity. A quality
mechanic could reward that change without requiring a second watering
schedule for every crop.

## Fruiting vegetables

All five grow as outdoor annuals. We balance the number of fruit over the
plant's productive lifetime. Each picking groups several days of production
into one harvest. A regrowth interval measures time until the next batch
is ready, including fruit already developing when the player picks.

| Variety | Growth days | Water | Days between picks | Total picks | Items per pick | Lifetime items |
| --- | ---: | ---: | ---: | ---: | ---: | ---: |
| Heirloom Tomato | 120 | 5 | 7 | 6 | 1–2 | 6–12 |
| Green Bell Pepper | 115 | 4 | 14 | 4 | 1–2 | 4–8 |
| Jalapeño Pepper | 125 | 4 | 7 | 6 | 3–5 | 18–30 |
| Piri Pepper | 165 | 4 | 7 | 8 | 5–8 | 40–64 |
| Globe Eggplant | 110 | 4 | 10 | 5 | 1 | 5 |

Use Late Spring through Late Summer for tomato and Early Summer through
Late Summer for the others. Favor Hot for all five. This approximates the
need for warmth. Even [pepper flowers can abort in extreme heat](https://extension.psu.edu/programs/master-gardener/counties/chester/how-to-gardening-brochures/growing-peppers).
The water estimates assume deep, regular watering. The Utah State comparison
above links irregular moisture to cracking, fruit damage and flower loss.

**Tomato.** [Brandywine](https://www.johnnyseeds.com/vegetables/tomatoes/heirloom-tomatoes/brandywine-organic-tomato-seed-2845.11.html)
is an indeterminate heirloom. Add six weeks of seedling growth to 78 days
from transplant. A [Tennessee trial, table 1](https://mastergardener.tennessee.edu/wp-content/uploads/sites/227/2021/02/HomeGardenVegetable-2016-2018-Trial-Report-grafted-tomatoes.pdf#page=3)
reported nine fruit per ungrafted Brandywine plant in 2016. Six picks
averaging 1.5 fruit reproduce that example. The cap models a finite outdoor
season. Indeterminate plants can continue flowering under favorable conditions.

**Peppers.** The resource pack shows green bells and jalapeños and red Piri
peppers. Add eight weeks of nursery time to the green harvest figures of
60 days for [Green Machine](https://www.johnnyseeds.com/vegetables/peppers/sweet-bell-peppers/green-machine-f1-bell-pepper-seed-5026.54.html)
and 70 for [a representative jalapeño](https://www.johnnyseeds.com/vegetables/peppers/hot-peppers/ps11435807-f1-jalapeno-pepper-seed-5028.51.html).
Both would take another 20 days to ripen red. Penn State gives six to eight
or more bells per plant. For [African bird's eye](https://kim.uni-hohenheim.de/fileadmin/einrichtungen/kim-relaunch/dateien/formulare/Literaturverwaltung_Saatgutbibliothek/Birds_Eye_fertig.pdf),
Hohenheim describes indoor sowing in January or February, summer harvests
and abundant small fruit. The starting point of its 95–120 day ripening
figure is unclear. Use 165 days as a provisional seed-to-red estimate.
The two hot pepper yield ranges are design estimates with lower confidence.

**Eggplant.** [Florida's growing guide](https://floridafresh.ifas.ufl.edu/PlantDetails/Details/17)
gives 90–115 days from seed and 70–90 from transplant. Use the seed
estimate directly. Adding [nursery time](https://extension.usu.edu/vegetableguide/tomato-pepper-eggplant/transplant-production)
to a transplant figure from a different region can give a longer result.
Five large fruit is an optimistic target for a short season. The best
performer in a [Maine trial](https://extension.umaine.edu/highmoor/wp-content/uploads/sites/48/2024/08/20240814_2023-Eggplant-Report.pdf#page=3)
produced almost five marketable fruit per plant.

The harvest limit includes the first pick. All five intervals
return the current models to the stage just
before maturity. The longest cycle is Piri at 214 growth days including all
pickings. That takes 71 hours and 20 minutes under ideal conditions, within
even a six-day summer. Manual watering and missed visits can extend it.

Piri is a useful benchmark for balancing high-maintenance crops. Its 214
growth days span 54 watering intervals for 40–64 peppers. Compare full
season yields and the effort to reach them when tuning irrigation or
recipes. Greenhouses could eventually let players overwinter these crops.

## Cucumbers, squash, pumpkins and melons

All seven are outdoor annuals favoring Hot. Use Late Spring through Late
Summer for cucumber and both summer squashes, Late Spring through High Fall
for pumpkin, and Early Summer through Early Fall for the melons. These
windows approximate warm soil at planting and the time needed to ripen
fruit before frost. The game uses the same window for sowing and growth,
so late sowing can still leave too little time.

| Variety | Source days | Growth days | Water | Days between picks | Total picks | Items per pick | Lifetime items |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| Garden Cucumber | 55–65 | 60 | 3 | 5 | 5 | 2–3 | 10–15 |
| Green Squash | 50–60 | 55 | 4 | 3 | 8 | 1–2 | 8–16 |
| Yellow Squash | 50–60 | 55 | 4 | 3 | 8 | 1–2 | 8–16 |
| Sugar Pie Pumpkin | 100 | 100 | 7 | — | 1 | 4–5 | 4–5 |
| Cantaloupe | 75–100 | 85 | 5 | — | 1 | 3–4 | 3–4 |
| Honeydew | 65–100 | 90 | 7 | — | 1 | 3–4 | 3–4 |
| Watermelon | 80–100 | 90 | 7 | — | 1 | 2–3 | 2–3 |

**Frequent picking.** [Iowa State's harvest guide](https://yardandgarden.extension.iastate.edu/how-to/vegetable-harvest-guide)
provides the maturity ranges and recommends checking slicing cucumbers
and zucchini every two to three days. [NC State](https://content.ces.ncsu.edu/childcare-center-production-gardens-3-growing-warm-season-fruits-and-vegetables-in-the-childcare-p)
describes daily picking at peak production. Washington State estimates
10–15 fruit for both [slicing cucumbers](https://extension.wsu.edu/pierce/mg-home/beginning-kitchen-gardening/growers-guides/cucumbers-3/)
and [summer squash](https://extension.wsu.edu/pierce/mg-home/beginning-kitchen-gardening/growers-guides/summer-squash/).
Group cucumber pickings into five batches. Smaller squash batches average
12 fruit over eight visits. The two elongated squash textures fit summer
types, so both can keep one preset. Leave False Pickle separate until its
disease mechanic is designed.

**Mature fruit.** Combine a vine's yield into one harvest even when fruit
ripen at different times. [Sugar Pie](https://dianeseeds.com/products/pumpkin-sugar-pie)
has a cultivar-specific estimate of four to five pumpkins in 100 days.
[West Virginia University](https://extension.wvu.edu/lawn-gardening-pests/news/2023/09/01/color-diverse-melons-exist-in-different-types)
gives three to four cantaloupes or honeydews and two to three watermelons
per vine. All three item textures depict whole fruit. Separate presets preserve
the different yields of cantaloupe and watermelon.

**Water.** [Utah State](https://extension.usu.edu/yardandgarden/research/water-recommendations-for-vegetables)
recommends similar weekly depths across the family. The intervals above
are design estimates. Cucumbers can turn bitter under water stress.
Cantaloupe needs particular attention during flowering and fruit set.
Honeydew and watermelon suit deep, infrequent watering. Reduced watering
near maturity could improve melon flavor in a future quality system.

## Grains and corn

Use single-harvest annuals. The wheat, oat and rice icons look like grouped
stalks. Count one small bundle per planted block. This unit represents
a gameplay choice. Each corn item represents one ear. Revisit
grain quantities when threshing, milling or cooking recipes define how
much food a bundle produces.

| Variety | Growth days | Water | Base window | Favorite | Yield |
| --- | ---: | ---: | --- | --- | ---: |
| Common Oat | 88 | 6 | Early Spring – High Summer | Cool | 1 |
| Hard Wheat | 95 | 7 | Early Spring – Late Summer | Temperate | 1 |
| Jasmine Rice | 115 | 2 | Late Spring – Early Fall | Hot | 1 |
| Sweet Corn | 80 | 4 | Late Spring – Late Summer | Hot | 1–2 |
| Dent Corn | 115 | 4 | Late Spring – High Fall | Hot | 1 |
| Blue Popcorn | 125 | 4 | Late Spring – High Fall | Hot | 3–4 |

**Small grains.** Treat Hard Wheat as hard red spring wheat for this pass.
[Manitoba Agriculture](https://www.gov.mb.ca/agriculture/crops/crop-management/pubs/days-maturity.pdf)
reports 90–100 days for spring wheat and 85–88 for oats. These are regional
examples. [FAO](https://www.fao.org/4/s2022e/s2022e07.htm) gives a broader
120–150 day benchmark for the barley, oats and wheat group. Prefer the
regional figures for short spring crops. [South Dakota State](https://extension.sdstate.edu/planting-considerations-oats-south-dakota)
recommends early sowing for cool conditions. [Wheat tillering](https://extension.umn.edu/agriculture/crop-production/small-grains/spring-wheat-growth-and-development-guide)
makes the number of stalks variable. A separate winter wheat variety
could eventually distinguish fall establishment, winter dormancy and
spring growth.

**Jasmine Rice.** Use Jasmine 85 as an explicit proxy. [Ghana's Ministry of
Food and Agriculture](https://mofa.gov.gh/site/images/pdf/production_guides/RICE_Production_Guide.pdf#page=6)
lists 110–115 days. Keep ordinary farmland. [IRRI's alternate wetting and
drying practice](https://ghgmitigation.irri.org/mitigation-technologies/alternate-wetting-and-drying)
provides a precedent for intermittent irrigation. A two-day interval is
a gameplay estimate. At 58 drinks for one bundle, rice is the first crop
to check when balancing irrigation and recipe output.

**Corn.** Each harvest target has its own preset. [Minnesota Extension](https://extension.umn.edu/garden-and-home/yard-and-garden/gardening-in-minnesota/growing-sweet-corn)
lists Delectable at 80 days. Pick sweet corn at the [milk stage](https://yardandgarden.extension.iastate.edu/faq/when-should-i-harvest-sweet-corn)
and combine the primary and possible second ear in one harvest. For dent
corn use Manitoba's 110–120 calendar days for grain corn and budget one
full ear. [Relative maturity ratings](https://www.canr.msu.edu/beginning-farmer/uploads/files/BFRDMG_Plants_Seed.pdf#page=6)
are unreliable as literal day counts. Model Blue Popcorn after
[Mini Blue](https://www.rareseeds.com/collections/corn-seeds/products/corn-mini-blue-popcorn).
Its three to four small ears mature in 100–110 days and dry on the stalk
for a further two to four weeks. Include drying in the 125 days. Extra
ears need not mean extra grain by weight.

All watering intervals are design estimates. [Missouri Extension](https://extension.missouri.edu/programs/irrigation/row-crop-irrigation)
describes changing water demand during corn development. A single
four-day interval approximates the need to protect grain filling.

## Berries

Maturity estimates for berries usually start with nursery plants, crowns
or rooted canes. Treat the planting item as that material. Growing named
cultivars from actual seed would introduce variability and often extra years.
The textures represent individual berries except for the blueberry cluster.

The four woody berries grow from Early Spring through Late Fall.
Camarosa grows from High Fall through Early Summer. The narrower
production windows below apply once mature. Favorite climates extend
both intervals. Water columns give days between drinks in each phase.

| Variety | Maturity days | Water growing | Production window | Favorite | Days per pick | Water producing | Picks per season | Items per pick | Dormancies |
| --- | ---: | ---: | --- | --- | ---: | ---: | ---: | ---: | ---: |
| Camarosa Strawberry | 173 | 3 | Early Spring – Early Summer | Temperate | 7 | 3 | 6 | 3–5 | 3 |
| Heritage Raspberry | 140 | 4 | High Summer – High Fall | Temperate | 10 | 7 | 6 | 6–10 | 9 |
| Blackberry | 351 | 5 | Early Summer – Late Summer | Temperate | 14 | 10 | 6 | 6–10 | 7 |
| Northern Blueberry | 716 | 4 | Early Summer – Late Summer | Cool | 14 | 7 | 6 | 4–6 clusters | 29 |
| Gooseberry | 1085 | 5 | Late Spring – Early Summer | Cool | 10 | 10 | 4 | 8–12 | 14 |

**Limits.** The woody berry harvest caps and reduced watering after
establishment are gameplay estimates. Gooseberries have a shorter picking
period. A mature plant rests without drinking while waiting for production,
holding ripe fruit or resting after its last pick. Zero production watering
days would remove watering altogether after maturity. No current berry uses
zero. Unpicked fruit and partial production are lost when production ends.
Dormancy resets the picking allowance and preserves perennial maturity.
Nine dormancies allow the planting season and nine returns, including
establishment time.

**Two clocks.** Add one picking interval to maturity for the first harvest.
This preserves the original 180, 150, 365, 730 and 1095 day estimates under
continuous favorable conditions. Plant growth can span seasons. The
gooseberry still takes 365 active hours including its first batch, but
can now establish outside its short harvest window. A late start or
insufficient water can push first harvest into a later farming year.

**Camarosa.** Strawberries are perennials. Growers in warm regions commonly
treat Camarosa as an annual, planting in fall and replacing it after the
spring harvest. Keep that schedule and let the plant live on like a garden bed.
In [NC State's Clayton trial](https://content.ces.ncsu.edu/strawberry-cultivar-evaluation-in-north-carolina-results-2025-2026-season),
planting on October 7 preceded the trial's April 9 harvest start by 184
days. Camarosa yielded 526 g per plant. Six weekly batches of three to five
berries give 18–30 fruit over 35 days. This estimates fruit count from the
scale of the crop. Grow through winter and gate fruit to spring, so the 180 days
can span the same part of the year as the trial. Counting all of it as
active growth still compresses overwintering.

June-bearing beds last three to five years according to
[Minnesota](https://extension.umn.edu/strawberry-farming/choosing-strawberry-production-system)
and [Maine](https://extension.umaine.edu/publications/2067e/). These figures
cover renovated beds, not Camarosa in particular. Three dormancies allow four
growing seasons including establishment. Plants that mature in their second
season fruit in three springs. Off-season starts in High Summer, or lasts
through Late Summer alone in Temperate. Yield stays constant with age.

**Heritage and blackberry.** A [bramble crown outlives its canes](https://extension.unh.edu/resource/growing-fruits-raspberries-and-other-bramble-crops-fact-sheet).
[Colorado State](https://extension.colostate.edu/resource/growing-raspberries-in-colorado-gardens/)
lists Heritage as fall-bearing on first-year canes and gives 10–15 years
for a healthy raspberry patch. Use 150 days as a spring-to-fall estimate.
Model a conventional second-year blackberry with a productive life of
[seven to nine years](https://vegetables.tennessee.edu/wp-content/uploads/sites/167/2022/03/Blackberry-Prod.-PickTN22.pdf#page=32).
The [UC irrigation guidance](https://ipm.ucanr.edu/home-and-landscape/cultural-tips-for-growing-blackberry-and-raspberry/)
informs the watering estimates. Individual cane pruning would add detail
if brambles eventually have their own behavior.

**Northern Blueberry.** Assume northern highbush. [Minnesota Extension](https://extension.umn.edu/garden-and-home/yard-and-garden/gardening-in-minnesota/growing-blueberries)
advises removing flowers for two years and describes stronger yields after
five. [Maryland Extension](https://extension.umd.edu/resource/growing-blueberries-mid-atlantic-fs-2025-0766)
reports lifespans of 30 years or more. Moist acidic soil and compatible
pollinizers are candidates for future quality or synergy rules.

**Gooseberry.** [Cornell](https://www.hort.cornell.edu/fruit/mfruit/gooseberries.html)
describes cool, moist sites and a short June harvest. [Kentucky's crop
profile](https://ccd.uky.edu/sites/default/files/2024-11/ccd-cp-006_gooseberries-and-currants.pdf#page=3)
gives three years to first harvest, four to full production, four to eight
pounds per mature bush and at least 15 productive years with good care.
The two-window base interval is already generous for a short harvest.

## Grapes, coffee and tea

Use perennial farmland crops. Grow all eight from Early Spring through
Late Fall, leaving a winter break even in the favorite climate. The
production windows below use the same favorite as growth. For tropical
coffee, winter rest is a game simplification. All day counts are active
growth days. Water is the interval during establishment and production.

| Variety | Maturity days | Water | Production window | Favorite | Days per pick | Picks per season | Items per pick | Dormancies |
| --- | ---: | --- | --- | --- | ---: | ---: | ---: | ---: |
| Concord Grape | 630 | 7 → 0 | Late Summer – High Fall | Temperate | 100 | 1 | 16–24 | 24 |
| White Grape | 630 | 7 → 0 | High Summer – Early Fall | Temperate | 75 | 1 | 16–24 | 24 |
| Candy Grape | 630 | 7 → 0 | Late Summer – High Fall | Temperate | 25 | 4 | 4–6 | 24 |
| Arabica Coffee, Turbo Coffee | 1080 | 7 → 7 | Late Summer – Late Fall | Hot | 15 | 3 | 10–15 | 19 |
| Camelia Tea, Herbal Tea, Sunset Tea | 526 | 5 → 5 | High Spring – Early Fall | Temperate | 14 | 12 | 6–10 | 29 |

**Grapes.** Start with a rooted vine. [Minnesota Extension](https://extension.umn.edu/garden-and-home/yard-and-garden/gardening-in-minnesota/growing-grapes)
recommends regular water for two growing seasons. Established roots usually
suffice except in drought or freely draining soils. This motivates zero
supplemental water after maturity. The crop still requires light.
[Cornell](https://nygpadmin.cce.cornell.edu/pdf/newsletter_notes/pdf97_pdf.pdf#page=23)
places Concord seed maturity around 100 days after bloom. Use that as
a ripening estimate. [Ohio State](https://ohiograpeweb.cfaes.ohio-state.edu/sites/grapeweb/files/imce/pdf_factsheets/Variety%20Recommendation%20for%20Ohio.pdf#page=9)
classifies Concord as late and white Himrod as very early, with 75 days
from bloom to harvest for Himrod. Use Himrod as the White Grape proxy.
The production window permits ripening and picking throughout. It cannot
guarantee a particular harvest date.

[Oregon State](https://extension.oregonstate.edu/catalog/ec-1639-growing-table-grapes)
gives 15–35 pounds for a well-managed mature vine. The in-game plant
occupies a small plot. Budget 16–24 bunches as a conservative design
estimate. The one-pick vines remain planted after harvest.
Candy Grape splits the same output into four batches, consuming two sugar
each. Its eight-sugar store covers one complete season. The 25-season
lifespan is a tuning choice informed by [vine productivity with age](https://bren.ucsb.edu/sites/default/files/2021-01/Wineries_FinalReport.pdf#page=15).

**Coffee.** The [World Bank](https://documents1.worldbank.org/curated/en/742561468766194048/pdf/multi-page.pdf#page=38)
describes first harvest after three to four years. [UC Agriculture and
Natural Resources](https://ucanr.edu/sites/default/files/2020-07/330168.pdf#page=20)
gives about nine months from bloom to harvest for Arabica and describes
selective picking. Use 1095 days to the first batch. Fifteen days models
a picking round among overlapping cherries. A separate flowering timer
would be needed to represent the full annual development cycle.
[Florida Extension](https://ask.ifas.ufl.edu/publication/hs306) describes
yields in pounds of dried beans. Keep the existing 10–15 items per pick
as an abstraction until processing defines serving sizes. Turbo Coffee
can store three lightning charges, enough for three picks.

**Tea.** [India's tea industry overview](https://cag.gov.in/uploads/download_audit_report/2011/Union_Performance_Scientific_Department_Tea_Development_10_2011_Chapter_1.pdf#page=1)
places the first light harvest in year two and full production several
years later. Use 540 days to the first pick. [Washington State](https://wpcdn.web.wsu.edu/extension/uploads/sites/25/2025/06/Tea-Planting-and-Establishment-1.pdf#page=2)
advises resting plants through the colder months. A [tea field study](https://journals.sta.uwi.edu/ojs/index.php/ta/article/view/2504/0)
compared 7, 14 and 21 days between picks. Use the middle interval.
Count the leaf sprig icon as one picked shoot. Herbal Tea has no specified
species, so sharing tea rules is provisional. Sunset Tea needs 60
minutes of sampled rain for twelve picks starting with no stored rain.
Its four-charge capacity requires replenishment during the season.

The coffee and tea water intervals, yield caps and lifespans are game
estimates. With manual watering, first harvest takes about 90 watering
intervals for grapes, 157 for coffee and 108 for tea before rain or
seasonal interruptions. Reassess establishment costs alongside irrigation.

## Pineapple and pitayas

Use High Spring through High Fall for growth and Hot as the favorite
climate. These outdoor windows approximate warmth and leave a winter
break for harvest counters. Count a pineapple sucker or rooted cactus
cutting as the planting item. The fruit textures represent individual fruit.

| Variety | Maturity days | Days per pick | First harvest | Water growing → producing | Production window | Picks per season | Fruit per pick | Dormancies |
| --- | ---: | ---: | ---: | --- | --- | ---: | ---: | ---: |
| Queen Pineapple | 365 | 150 | 515 | 10 → 7 | Late Spring – High Fall | 1 | 1 | 2 |
| Red Pitaya | 205 | 65 | 270 | 14 → 7 | Late Spring – Early Fall | 5 | 2–3 | 19 |
| Yellow Pitaya | 300 | 125 | 425 | 14 → 7 | Late Spring – Early Fall | 3 | 2–3 | 19 |

**Queen Pineapple.** [Assam's horticulture guide](https://diragri.assam.gov.in/sites/default/files/swf_utility_folder/departments/diragri_medhassu_in_oid_4/portlet/level_2/11%28A%29.1.pdf#page=2)
covers Queen, Kew and Mauritius. Established planting material can flower
after 12 months, versus 19–20 months for crowns. Allow another five months
to ripen. [Florida Extension](https://gardeningsolutions.ifas.ufl.edu/plants/edibles/fruits/pineapple/)
reports a wider 18–32 months from planting, drought tolerance and weekly
watering on sandy ground. Assam suggests fortnightly irrigation in long
droughts. The two watering intervals are game estimates.

A pineapple rosette fruits once. A side shoot can replace it on the same
plot. Assam describes a main crop plus two such follow-up crops (ratoons).
[Hawaii's production guide](https://www3.ctahr.hawaii.edu/tpss/research_extension/rxsoil/pineapple.htm)
gives roughly another year for the second crop. Represent the whole clump
with one pick per growing season and two dormancies. That permits at most
three fruit. Missing the first season costs a pick because dormancy counts
during establishment. A future alternative could drop plantable shoots
and retire the spent rosette.

**Pitayas.** [Florida Extension](https://ask.ifas.ufl.edu/publication/HS303)
reports that many cuttings fruit in six to nine months. Use nine months
for Red. Treat Yellow as Selenicereus megalanthus. A [review of yellow
pitahaya, section 4](https://www.mdpi.com/2304-8158/14/2/202)
reports about 14 months from transplanting to bearing and compares full
fruit development cycles of 60–70 days for red and 125 for yellow.
The maturity days above are the remainder after subtracting one cycle.
Post-pollination timing alone can be shorter. In nature, overlapping
flowers and fruit allow multiple batches to develop at once.

[Kerala's Farm Information Bureau](https://www.fibkerala.gov.in/sites/default/files/inline-files/KKE%20%202023%20DECEMBER.pdf#page=46)
describes four to six cycles a year and a 25-year economic life.
Use 20 growing seasons as a provisional lifespan. Five red and three
yellow batches occupy 325 and 375 active days respectively. The smaller
yellow cap reflects slower sequential production in the game. Batch
sizes are estimates for the compact models. Keep sand, red sand,
daylight and two blocks of clearance. Water every 14 growth days during
establishment and every seven during production. Real pitayas
need drainage and can benefit from irrigation. Their brief night bloom
and dependence on cross-pollination in some varieties suggest a future
bonus for compatible neighbors.

**Water storage.** Farmland uses native moisture. Planted sand holds one
drink in the crop root's `WATERED` tag. The watering can and local rain
can fill it. Green Thumb shows roughly when the plant runs dry. Only a successful
watering-can use produces splash feedback. There are no recurring effects.

**Models.** With eight
models, the existing age formula returns pineapple to index 4, red pitaya
to 5 and yellow pitaya to 4 after a pick. The resource pack shows the
ripe fruit at index 7. Check the transition on Paper before changing the
display logic.

## Mushrooms

Treat a block as a patch. One pick collects a flush of 2–4 mushrooms,
even though each of the four-stage models shows a single mushroom.
All times below are growth days. Water columns give days between drinks
during establishment and production respectively.

| Patch | Growth | Production | Favorite | Establish + flush = first | Water | Picks | Max light |
| --- | --- | --- | --- | --- | --- | --- | --- |
| Portobello | All year | All year | Temperate | 10 + 8 = 18 | 3 / 2 | 3 per planting | 7 |
| Morel | Early Spring–Late Spring | Early Spring–Late Spring | Cool | 40 + 15 = 55 | 5 / 2 | 2 per year | 3 |
| Fly agaric | Early Summer–Early Winter | Late Summer–Early Winter | Cool | 16 + 8 = 24 | 5 / 3 | 3 per year | 5 |

**Portobello.** Treat planting as starting with a prepared, colonized
bed. [Penn State Extension](https://extension.psu.edu/forage-and-food-crops/mushrooms/production-and-harvesting)
reports first picking 15–21 days after casing and flushes every 7–10
days. Allow 18 days from this starting point and eight days between flushes. [Penn State's production guide](https://extension.psu.edu/basic-procedures-for-agaricus-mushroom-growing)
describes three or four flushes with most of the yield in the first two.
Use three equal batches and retire the bed on the last pick. A perennial
with a seasonal cap would stay exhausted forever under year-round rules.

**Morel.** Keep the spring season. [Wisconsin DNR](https://dnr.wisconsin.gov/wnrmag/2021/Spring/Forage)
reports March through May depending on location and favorable conditions
after rain. A [study of cultivated Morchella sextelata](https://www.frontiersin.org/journals/microbiology/articles/10.3389/fmicb.2023.979835/full)
sampled primordia on day 40 and fruiting bodies on days 55, 65 and 90.
Use day 55 as a first-pick estimate. Sampling dates cannot establish
the number or spacing of flushes. Allow two picks 15 days apart to
represent a short spring crop. Keep the established patch across winters.

**Fly agaric.** The [Woodland Trust](https://www.woodlandtrust.org.uk/trees-woods-and-wildlife/fungi-and-lichens/fly-agaric)
places fruiting in late summer through early winter and describes the
partnership with tree roots. Keep early summer for establishment and
gate fruiting separately. A nearby birch or pine could give a future
synergy bonus. Assume an established woodland colony for now. Retain
the existing 24 and eight days as game estimates. Allow three flushes
each year and preserve the colony through dormancy.

**Gameplay estimates.** Keep the existing soils and darkness thresholds
for cave farming. Real woodland mushrooms can fruit in daylight. Use
the watering can and stored drink on podzol, moss and mycelium to
represent moisture. Sheltered patches have little access to rain.
The intervals correspond to 100 or 60 minutes during
establishment and 40 or 60 minutes during production. Review the morel
in particular. Its first two picks take 70 active days (23 hours
20 minutes) and about 23 drinks with continuous hydration. Returning
patches need only 30 active days. Portobello yields 6–12 items in 34
days, morel 4–8 per spring and fly agaric 6–12 per fruiting season.

**Implementation.** Use the existing seasonal production, lifetime and
water rules. Update mushroom lore and check the four-stage artwork.
At maturity the display returns to index 1
for portobello and index 2 for both woodland species after a pick.
Check whether a visible mushroom while waiting for the season feels
right, especially on fly agaric.

## Underwater crops

Keep the existing sprout, base, middle and tip models. A planted column
starts at height one. Left-clicking removes the selected segment and
everything above it, keeping at least the base. Each removed segment
yields one item. The old two and three days are **per segment**, so
Nori filled in six growth days and Wakame in eighteen. Neither previously
had a season or a production limit.

| Crop | Growth | Favorite | Height | First segment | Each further segment | Full column | New segments per year |
| --- | --- | --- | --- | --- | --- | --- | --- |
| Nori | High Fall–Early Spring | Temperate | 4 | 50 | 12 | 74 | 12 |
| Wakame | Late Fall–High Spring | Cool | 7 | 20 | 20 | 120 | 6 |

**Nori.** Use Japanese cultivated laver as the reference. The
[FAO Porphyra profile](https://www.fao.org/fishery/docs/DOCUMENT/aquaculture/CulturedSpecies/file/en/en_nori.htm)
reports 50 days at sea before the first cut of P. yezoensis, then
10–15 days between cuts and 10–12 harvests annually.
[Japan's agriculture ministry on Saga nori](https://www.maff.go.jp/j/pr/aff/2104/producer02.html)
describes November through March picking across two sets of nets.
Treat the column as a farm plot that stores up to three cuts. A
single segment represents a cut. Allow 12 segments across the season,
including the first. Only the first new segment of the season takes
50 days, even if the player cuts back to the base repeatedly. Four
full collections take 182 active days (60 hours 40 minutes) if picked
promptly. A full column takes 36 days to refill after the first cut.

**Wakame.** The [FAO account of Korean farms](https://www.fao.org/4/ag165e/AG165E05.htm)
describes winter and spring harvests from December through May.
A [Yuriage field trial, pp. 79–80](https://www.jstage.jst.go.jp/article/algalscitechnol/18/1/18_77/_pdf/-char/en)
started cultivation on December 1, 2019 and harvested from March 24
through May 1, 2020 after a delay. Multiple farm visits do not show
that a single frond regrew seven times. Use about four months to fill
a column. The six segments divide one crop into equal shares. Early
trimming trades size for immediate access to some yield. The 20-day
first segment is a gameplay estimate for a small cutting. A full
crop takes 40 active hours and fits within the 24-hour catch-up cap
only in multiple visits if left unloaded.

**Seasonal behavior.** Replace the climate allowlists with GrowingSeason
and retain Overworld source water, daylight, sand (including red sand),
gravel and clay. No manual watering, salinity check, nets or ropes.
The favorite climates and exact windows are game choices. Even the
shortest six-window interval supplies 864 potential growth days.
Without a limit a continuously trimmed Wakame could produce 43 items
in that interval, over seven full columns.

Count successful additions above the base, independent of how often
a player trims. At the limit stop adding segments, keeping the column
harvestable. At dormancy return to the sprout without drops, reset
the count and restart establishment next season. The persistent base
represents a renewed plot. Use the existing missed-season checks and
growth lock. Show remaining production in admin inspection. Cuts
retain completed growth days toward the next segment and restart the
current day. A full column cannot bank idle time.

## Apples

All three apples originally shared the oak profile, 180 days to maturity,
High Spring–Early Fall growth and Late Summer–Early Fall fruit. Temperate
climate extends both intervals. Keep the profile and distinguish the
harvests by cultivar.

| Cultivar | Reference harvest | Base fruit window | Base real days available |
| --- | --- | --- | --- |
| Honeycrisp | Mid-September | Early Fall | 2–3 |
| Red Delicious | September–October | Early Fall–High Fall | 4–6 |
| Granny Smith | Late October | High Fall | 2–3 |

[Oregon State's harvest table](https://extension.oregonstate.edu/catalog/fs-147-picking-storing-apples-pears)
compares all three in the same climate. Use September and October as
Early and High Fall. These are windows for new apples to appear. Leave
existing apples pickable until their leaves fall.

**Seasons.** Grow from High Spring through High Fall everywhere. Start
one window earlier in Temperate. The favorite climate also extends
fruit production, subject to the same cutoff. The deciduous shedding schedule blocks apple
growth and fruit production in Late Fall and winter. In Temperate, Honeycrisp and Red Delicious
both produce from Late Summer through High Fall (6–9 real days).
Granny Smith produces from Early Fall through High Fall (4–6 days).
All other climates use the base dates.

**Time to bearing.** Treat apple seeds as a stand-in for planting a
grafted nursery tree. [Virginia Tech](https://www.pubs.ext.vt.edu/content/pubs_ext_vt_edu/en/426/426-841/426-841.html)
explains why seedlings do not reliably reproduce the cultivar.
[Illinois Extension](https://extension.illinois.edu/fruit-trees/management)
lists 2–4 years to bearing for dwarf trees, 3–4 for semi-dwarfs and
4–6 for standards. Use three years (1,095 healthy growth days) as an
orchard estimate shared across cultivars. Rootstock is not selectable.
This amounts to 365 active hours or 15 days 5 hours, up from 60 hours.
Seven windows supply 1,008–1,512 potential days before accounting for
the monthly calendar constraint. Eight supply at least 1,152. Late
planting, stalls, missed fruit windows and the 72-day catch-up limit
can push first harvest into a later farming year. Do not equate 1,095
growth days with three calendar months.

**Structure.** Keep first log at day 14 and target full structure by
day 180. Use a separate bearing threshold. Previously one setting controlled
both log growth and the age at which trees could bear fruit. With
22–51 target logs, stretching both to 1,095 would move the second log
target to 22–52 healthy days after the first (7 h 20 min to 17 h 20 min).
Cap the structural interpolation at its target while continuing to
accumulate healthy days toward bearing. Keep the existing lifetime wood
budget and the hourly timer beginning at bearing age.

**Water and pollination.** [Minnesota Extension](https://extension.umn.edu/garden-and-home/yard-and-garden/gardening-in-minnesota/growing-apples)
recommends full sun, about an inch of water per week including rain
during the growing months and a second variety for pollination.
Heavy cropping can lead to alternate bearing. Keep watering every
three growth days to first log (about five drinks), then use healthy
roots and daylit foliage as the abstraction for an established tree.
Weekly manual watering through bearing would add roughly 155 drinks
on a dry site. Consider a future bonus for a compatible nearby apple
with overlapping bloom. Ripening dates alone cannot establish that.

**Yield and life.** Illinois lists a 15–20 year tree life for semi-dwarfs
and much higher yields on older trees than on young ones. Bushels per
tree do not translate cleanly to the handful of apples in a Minecraft
canopy. Retain one apple plus one per eight full-sun leaves, so 40
such leaves allow six hanging apples. This is a storage limit. At 20
available sites the chance is 30% per real hour. With constant sites,
continuous loading and immediate picking, a single window gives about
14–22 apples in expectation, two windows about 29–43. Actual attempts
require a healthy tree and are never replayed during catch-up. Three windows give about 43–65. Red
Delicious has a throughput advantage outside Temperate climates. Measure it on Paper
before adding annual limits or adjusting the chance. Keep trees alive
indefinitely for now. If age matters later, retire fruit production
while preserving the structure players have grown.

## Cherries and Simca plum

Keep the existing cherry and plum profiles. Both originally reached full
structure and bearing age at day 180. All three cherries originally
fruited from High Spring through Late Summer, and plum throughout summer.
Keep the structural target, separate bearing age and narrow the fruit
windows. Use High Spring–High Fall for planting and growth on all four.
The favorite climate adds Early Spring. Leaf shedding blocks Late Fall.
Use the same favorite for growth and fruit.

| Variety | Favorite | Bearing days | Base fruit season | Favorite fruit season |
| --- | --- | ---: | --- | --- |
| Queen Anne Cherry | Temperate | 1,460 | Early Summer | Late Spring–High Summer |
| Black Cherry | Temperate | 1,460 | Early Summer–High Summer | Late Spring–Late Summer |
| Morello Cherry | Cool | 1,095 | High Summer–Late Summer | Early Summer–Early Fall |
| Simca Plum | Temperate | 1,095 | High Summer–Late Summer | Early Summer–Early Fall |

**Identity and picking dates.** Interpret Black Cherry as a dark sweet
orchard cherry using Bing as a proxy. The paired cherries in the pack
and shared orchard profile favor this reading. The name alone could
also mean [wild black cherry, Prunus serotina](https://research.fs.usda.gov/silvics/black-cherry),
a forest species with a different life history. Keep all item names.

[UC Davis Foundation Plant Services](https://fps.ucdavis.edu/treedetails.cfm?v=1034)
lists Queen Ann among the names for Napoleon (Royal Ann) and puts
ripening alongside Bing. [Washington State University](https://extension.wsu.edu/pnw-gardeners-handbook/chapter-8-home-orchards/)
places Royal Ann roughly a week earlier and Bing around the June–July
boundary. Let them overlap in Early Summer. The extra High Summer window
for Black models the uncertainty around that boundary. It doubles the
base opportunity for production, so compare both on Paper.

[The RHS Morello profile](https://www.rhs.org.uk/plants/63690/prunus-cerasus-morello-c/details)
describes a self-fertile acid cherry picked from late July into early
August, capable of cropping in partial shade. Cool is a gameplay choice.
Keep the existing daylight and full-sun mechanics. A future option is
to give Morello some credit for daylit leaves below skylight 15.

Treat Simca as [Simka, also called Sim-Ka Rose](https://fps.ucdavis.edu/treedetails.cfm?v=3454).
The UC Davis record describes a dark-skinned, self-compatible plum
ripening July 15–August 1 at its California origin, holding on the tree
until mid-August. The item art fits. Regional harvest dates are guides
to the windows, not a simultaneous trial of all four cultivars.

**First fruit and time budget.** As for apples, count from planting
nursery stock. [Illinois Extension](https://extension.illinois.edu/fruit-trees/management)
reports 4–7 years to bearing for standard sweet cherries, 3–5 for plums
and 2–3 for several named sour cherries. [Iowa State Extension](https://yardandgarden.extension.iastate.edu/faq/how-soon-will-newly-planted-fruit-tree-begin-bear-fruit)
gives 3–5 years for tart cherries and plums. Choose four years for sweet
cherries and three for Morello and Simca. Keep the existing day 14 log
transition and three-day watering until then (about five drinks).
Root and leaf health take over.

At 72 growth days per real day these ages take about 20.3 and 15.2
active days. Even a perfect Early Spring start in the favorite climate
has at most six windows through Late Summer (1,296 growth days). Sweet
cherries therefore miss their first year's crop, even with no stalls.
A Morello or Simca in its favorite climate can still reach bearing age
during its first fruit season if planted early enough. The 24-hour
catch-up limit makes regular loading important. Healthy age carries
across winters. No need for a separate year counter.

**Yield and future work.** Keep one item per successful attempt. The
cherry items already depict pairs. With one extra site of hanging
capacity per eight full-sun leaves, 40 leaves allow six items at once.
At 20 continuously available sites with prompt picking and full loading,
one to four windows give roughly 14–22, 29–43, 43–65 or 58–86 expected
items respectively. No annual cap or age retirement yet. Illinois lists
15–20 useful years for standard sweet cherry and plum. The named sour
cherries in its shorter-lived group are different cultivars from Morello.

A pollination system would need cultivar compatibility. [Missouri
Extension](https://extension.missouri.edu/publications/g6001) specifically
lists Bing and Royal Ann as incompatible. Avoid making them a required
pair. Consider a compatible sweet cherry such as Stella for a future
orchard expansion, with bloom overlap checked for the intended partner.

## Mediterranean evergreens

Warm-season growth and ripening follow separate intervals. All three
keep their leaves year-round and favor Hot climates.

| Variety | Structural days | Bearing days | Fruit season | With Hot bonus |
| --- | ---: | ---: | --- | --- |
| Eureka Lemon | 180 | 1,095 | Late Winter–Early Summer | High Winter–High Summer |
| Navel Orange | 180 | 1,460 | Late Fall–High Winter | High Fall–Late Winter |
| Picual Olive | 270 | 1,095 | High Fall–Early Winter | Early Fall–High Winter |

**Eureka Lemon.** [UC Riverside's Eureka accession](https://citrusvariety.ucr.edu/crc3005)
bears throughout the year with a main crop in late winter, spring and
early summer. Represent that peak with the existing hourly rolls. An
occasional fruit outside the peak is a future possibility. The variety
bears early and often carries fruit near the ends of its branches.

**Navel Orange.** Use [Washington Navel at UC Riverside](https://citrusvariety.ucr.edu/crc1241B)
as the reference for the generic Navel item. It ripens November through
January there and can hold ripe fruit on the tree for months. It is
seedless and produces no viable pollen. Treat the planting item as
nursery stock and leave it out of future pollen donor lists.

**Bearing age.** [UC Santa Clara](https://www.ucanr.edu/site/uc-master-gardeners-santa-clara-county/growing-great-citrus)
describes light production for the first three to four years.
[Clemson Extension](https://hgic.clemson.edu/factsheet/in-ground-citrus-production/)
reports five years for young grafted oranges in its growing region.
Use three years for precocious Eureka and four for Navel. These are
design estimates for the start of regular production, not exact first
flowering dates.

**Picual Olive.** [Spain's agriculture ministry chart, page 2](https://www.mapa.gob.es/app/MaterialVegetal/Docs/maduracion_olivo.pdf#page=2)
places Picual color change and ripening from October into December.
The green item art can represent an early picking. [Florida Extension](https://gardeningsolutions.ifas.ufl.edu/plants/edibles/fruits/olives/)
suggests first olives after three years and notes the importance of new
growth for future fruiting. Use that species estimate for Picual. Avoid
requiring an extra log per crop since lifetime wood growth is limited.

**Time and yield.** At 72 active days per real day, bearing requires
15 days 5 hours for lemon and olive, 20 days 6 hours 40 minutes for orange.
The current base summer provides only 432–648 days per year for citrus.
An orange outside Hot therefore needs at least three growing seasons.
Olive has four base windows (576–864 days). Keep watering through day 14,
then rely on roots, daylight and physical space. Keep the existing capacity
of six items at 40 full-sun leaves. With continuous loading, immediate
picking and 20 available sites, a three-window base allows
about 43–65 items in expectation and five windows about 72–108.
Actual production is limited by player presence and available sites.

**Seasonal behavior.** Planting, age, roots and wood follow the growth
interval. A mature tree can bear fruit during its ripening interval even
when wood growth is paused. Both activities share a survey when due
together. Fruit still requires a complete healthy tree, an unlocked root,
a free site and spare capacity. Missed hourly rolls never accumulate.

Leaf shedding overrides both intervals. Apples, cherries, plums and kiwi
shed gradually in Late Fall and remain bare from Early through Late
Winter. Evergreens have no shedding schedule. Check both local intervals
in inspection, particularly when a climate bonus reaches a shedding window.

## Hass avocado and kiwifruit

| Variety | Growth | Fruit | Favorite | Structural days | Bearing days |
| --- | --- | --- | --- | ---: | ---: |
| Hass Avocado | High Spring–Early Fall | Late Winter–High Summer | Hot | 270 | 1,095 |
| Gold Kiwi | High Spring–High Fall | Early Fall | Temperate | 120 | 1,095 |
| Kiwi | High Spring–High Fall | High Fall | Temperate | 120 | 1,095 |

**Hass.** [UC Agriculture and Natural Resources](https://ucanr.edu/sites/default/files/2016-09/166373.pdf#page=5)
places the first crop of most grafted trees in year three and peak
production around years eight to ten. [UC Riverside](https://avocado.ucr.edu/avocado-faqs)
gives a typical February through June or July picking period for Hass.
Some locations can hold fruit much later. The fruit softens after picking.
Use the moment it can be picked as the in-game event. In Hot climates
the bonus yields January–August. Represent the [seasonal shoot flushes](https://lovattresearch.ucr.edu/sites/default/files/2026-08/lovatt_fertilizer_applied_proper_time_increase_yield_fruit_size_2023.pdf#page=2)
with one warm growing interval. Earlier fruit production on a mature
tree represents fruit already developing from the previous bloom.

The [California Avocado Commission](https://californiaavocado.com/how-to/how-to-grow-your-own-avocado-tree/)
reports that 200–300 fruit are possible on a tree aged five to seven.
At 20 open sites and immediate picking the six-window game season gives
roughly 86–130 items in expectation. Capacity, player activity and tree
health limit actual production. Keep one item per pick. Compatible
neighbors and ripening after picking are possible future mechanics.

**Kiwi.** Model the generic green fruit after Hayward. [Oregon State](https://extension.oregonstate.edu/catalog/pnw-507-growing-kiwifruit-guide-kiwiberries-fuzzy-kiwifruit-pacific-northwest-producers)
describes the first crop in year three on trained vines and late October
to early November harvest maturity for Hayward in Oregon. Use October
because shedding removes the vines in November. The common bearing age
for both colors is an estimate. Let the arbor reach its structural target
early and keep the existing hanging segments. The first 120 days alone
previously sufficed for bearing.

[Zespri's New Zealand harvest guide](https://industry.zespri.com/media/1xrhawr1/j003326-harvesting-guides-2024-updates_contractor_digital.pdf#page=28)
places Gold3 before Hayward. Use the order only. [Auburn's work on
AU Golden Sunshine](https://etd.auburn.edu/bitstream/handle/10415/7207/AUETD%20Submission%20thesis%20J.%20Kelley.pdf?isAllowed=y&sequence=2#page=17)
gives a Northern Hemisphere example in late August to early September.
Neither gold cultivar is specified by the item. Choose September.
In Temperate climates Gold runs August–October and green September–October.
Only empty mature vine segments can bear. With five open sites, the
15% hourly chance gives about 7–11 fruit per base window under continuous
ideal conditions. A future pollination bonus should consider compatible
male vines. Two fruiting colors alone do not establish compatibility.

## Bananas and plantain

Treat Cavendish and Plantain as perennial clumps. Both reach structural
size at day 120 and bearing at day 365. The fantasy Blueshell Banana
keeps its original summer growth, 120-day bearing age and kill requirement.
All three still produce in Early–Late Summer, extended to Late Spring–
Early Fall in Hot climates. A displayed bunch drops 3–5 individual items
even where the artwork depicts several fruit.

[University of Hawaiʻi](https://www.ctahr.hawaii.edu/bbtd/downloads/HIBananaPMSP.pdf#page=7)
reports a first harvest after 12–15 months. [Florida Extension](https://ask.ifas.ufl.edu/publication/MG040)
gives 10–24 months depending on conditions and planting material.
[A University of Washington review](https://epar.evans.uw.edu/wp-content/uploads/2024/08/Evans_UW_Request_239_West_Africa_Bananas_and_Plantains_01_08_14_final_1.pdf#page=7)
reports about 8–12 months for bananas and plantains in West Africa.
Twelve months is a shared estimate. The apparent trunk consists of leaf
sheaths. [Hawaiʻi's harvest guidance](https://cms.ctahr.hawaii.edu/ckm/Home/Crops/Fruits-and-Nuts/Banana/Banana-General-Information)
describes cutting it back after harvest. Let the persistent model stand
for replacement shoots from the same underground plant.

Keep summer production as a yield compromise. With four free sites, the
14% hourly roll and four items per success on average give roughly 81–121
items over three windows or 134–202 over five. A full year at that rate
could produce about 376–417 items. These estimates require prompt picking
and continuous loading. Up to three bunches can hang at once. If annual
production controls are introduced, revisit year-round tropical harvest
and successive generations of shoots.

## Coconut palms and cocoa

| Variety | Structural days | Bearing days | Fruit season | Active real days to bearing |
| --- | ---: | ---: | --- | ---: |
| Dwarf Coconut | 365 | 1,460 | Tropical | 20.3 |
| Giant Coconut | 365 | 3,285 | Tropical | 45.6 |
| Forastero Cocoa | 365 | 1,095 | High Fall–Early Spring | 15.2 |
| Criollo Cocoa | 365 | 1,825 | High Fall–Early Spring | 25.3 |

**Shared tropical growth.** These four trees, Cavendish and Plantain
grow year-round in Hot climates. Elsewhere allow Early Spring through
Early Winter (ten windows). The two-window pause in the coldest part
of the year is a game compromise using the normal climate bonus. No
hard climate restriction or leaf shedding. Palms use the same interval
for fruit. A year-round interval gives 2,016–2,232 possible growth days
per month. Trees can still lose time to poor health, unavailable chunks
or more than 24 hours between visits.

**Coconuts.** The [FAO Pacific coconut guide](https://www.fao.org/4/x5425e/x5425e08.htm)
places first flowering near three years for dwarf and eight for tall
palms. Add one year for mature nuts. These examples represent the two
sizes in the pack. [Florida Extension](https://gardeningsolutions.ifas.ufl.edu/plants/trees-and-shrubs/palms-and-cycads/coconut-palm/)
describes overlapping fruit throughout the year and 50–200 nuts annually
at full production. With four free sites, immediate picking and continuous
loading the game gives about 94–104 nuts in a Hot year. Both sizes use
the same rules for hanging nuts near the trunk. Giant currently offers
no guaranteed yield advantage for its additional 25 active days. Review
whether its larger appearance alone is enough incentive. Immature drinking
nuts and fully mature nuts could be separate products later.

**Cocoa.** The [International Cocoa Organization](https://www.icco.org/faq/)
reports first crops after three to five years. A [historical Cornell
account](https://publications.dyson.cornell.edu/research/researchpdf/rb/1983/Cornell-Dyson-rb8333.pdf#page=62)
reports earlier production for Forastero and slower, lower-yielding Criollo.
Use the ends of the ICCO range to distinguish the two. These broad
groups contain varied planting material. A five-year wait for Criollo
is a design choice. Consider quality or recipe value as a future reward.

Use the main October–March crop in Côte d’Ivoire from the ICCO calendar
as a shared example. Hot climates extend it to September–April. The
smaller May–August crop is omitted. Keep actual cocoa pods on wood.
[Florida Extension](https://edis.ifas.ufl.edu/publication/HS307/pdf#page=3)
describes an understory tree with up to 50 pods annually and five to six
months of development per pod. A shaded tree with healthy daylit foliage
can still hold one pod at zero full-sun leaves. Keep the existing capacity
rule while assessing shade. A tree with ten open sites and continuous
picking could average 58–86 pods over the six base windows. More open
sites or a Hot climate increase that figure. Monitor output before adding
a separate fruit rate or annual ceiling. Count one pod as one game item.

**Care across this batch.** Keep three days per drink through day 14
(about five drinks), then require healthy roots and foliage. Tropical
trees' real moisture needs are abstracted after establishment. Structural
targets, hourly attempts, light-based capacity and pruning budgets remain
unchanged. All first-bearing estimates are minimum healthy age thresholds.
The next eligible hour, open sites and chance still determine the first
actual harvest.

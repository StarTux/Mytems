# Farming balance review

This dry-farm snapshot accompanies the [crop research](farming.md) and
[per-variety results](farming-balance.csv). It tests whether one planting
can reach a first pick, how much attention it takes and which differences
players might find hard to understand. It assigns no monetary value to items.

**Changed since this snapshot.** Camarosa Strawberry was simulated as an
annual growing from Early Spring. It now grows from High Fall and survives
three dormancies. Its CSV row, the first-pick counts and the planting
counts below still describe the old rules.

## The second watering pass

One daily watering pass left most crops without a first pick. A second
pass about ten minutes later matched the first-season pick counts of
attentive players staying an hour for all 48 varieties in the baseline.
The first drink can leave the soil visibly dry almost immediately.
Refilling it stores another drink that can cover time offline.
A player who thinks the first watering failed might have the same
experience as one who understands the reserve. A player who waters once
and leaves can fall far behind.

| Daily routine | First-season successes out of 48 | Annuals out of 34 | Perennials out of 14 |
| --- | ---: | ---: | ---: |
| 1 hour, one pass | 10 | 9 | 1 |
| 1 hour, two passes | 25 | 22 | 3 |
| 1 hour, refill whenever possible | 25 | 22 | 3 |
| 3 hours, refill whenever possible | 35 | 31 | 4 |
| Continuously loaded and tended | 47 | 34 | 13 |

**First playtest.** Plant two adjacent Red Potatoes at the start of
their Temperate season. Water both once, then refill only one after it
drinks. Inspect both before leaving and on return. A player should be
able to distinguish a hydrated crop with an empty reserve from one
with a full reserve. Green Thumb shows roughly when the plant runs dry,
including the reserve, and adds “Room for more water” while the reserve
is empty. The difference is particularly hard to see without it
on mushroom and pitaya substrates. Check that players act on this before
changing growth speeds or adding irrigation.

## Session boundaries and the calendar

- In the baseline, a three-day drink expires after an hour. Garden
  Cucumber reached 56 of 60 days in ten one-hour visits. Staying 65
  minutes each evening gave time to refill again and produced three picks.
  Camarosa Strawberry reached 176 of 180 days in fifteen three-hour visits.
  At 185 minutes it gave all six picks. These are threshold examples,
  not exact recommended login lengths. Server ticks and the time of the
  first drink shift the boundary.
- Across four test calendars, the number of Temperate varieties producing
  at least once ranged from 7–11 with one pass, 25–30 with attentive
  one-hour visits, 33–36 with three hours, and 47 with continuous care.
  With three-hour visits, the baseline Hot climate gave six Jalapeño,
  three Piri and six Tomato picks versus zero, zero and three in Temperate.
  Climate already matters considerably without a direct penalty.
- An annual loses progress at dormancy. Strawberry, Globe Eggplant,
  Green Bell Pepper, Jalapeño, Jasmine Rice and Piri never reached a
  first pick with attentive one-hour visits in any of the twelve
  calendar/climate combinations. Some can work with extra visits or rain.
  Garlic grows year-round and can simply continue beyond the 30-day test.
- A perennial retains establishment progress. Gooseberry missed its
  first picking window even under continuous baseline care. Late Spring
  and Early Summer were over by day ten, before 1,085 growth days
  (over 15 real days) could elapse. Repeating the baseline, it took about
  216 elapsed days to first pick at one hour daily, or 126 at three.
  Northern Blueberry took 158 and 68 days respectively. These multi-month
  waits merit a separate review of perennial establishment and production
  windows. They are distinct from the question of yield after maturity.

## Seasonal availability

Each cell lists **Cool / Temperate / Hot**. Planting covers the 48
modeled crops. Production counts the windows in which an established
crop may complete a pick, before water, time, exhaustion and other checks.
Trees count 19 non-fantasy varieties eligible to attempt new fruit.
Already hanging fruit can remain pickable beyond those dates.

| Window | Planting | Crop production | Mature tree production |
| --- | ---: | ---: | ---: |
| Early Spring | 24 / 27 / 27 | 15 / 20 / 15 | 6 / 6 / 6 |
| High Spring | 30 / 30 / 40 | 21 / 20 / 33 | 4 / 4 / 6 |
| Late Spring | 41 / 40 / 47 | 35 / 35 / 41 | 4 / 6 / 6 |
| Early Summer | 48 / 47 / 47 | 43 / 44 / 42 | 9 / 9 / 8 |
| High Summer | 46 / 47 / 46 | 44 / 44 / 43 | 8 / 9 / 9 |
| Late Summer | 44 / 45 / 43 | 43 / 44 / 42 | 6 / 10 / 7 |
| Early Fall | 33 / 35 / 42 | 31 / 33 / 39 | 6 / 8 / 10 |
| High Fall | 27 / 29 / 32 | 19 / 24 / 26 | 8 / 10 / 9 |
| Late Fall | 21 / 16 / 22 | 13 / 10 / 12 | 6 / 6 / 6 |
| Early Winter | 8 / 10 / 4 | 6 / 4 / 4 | 6 / 6 / 6 |
| High Winter | 3 / 2 / 2 | 3 / 2 / 2 | 3 / 3 / 8 |
| Late Winter | 14 / 11 / 3 | 12 / 5 / 2 | 4 / 4 / 7 |

**High Winter is a starter gap.** Silverskin Garlic is the only modeled
farmland crop plantable in every climate then. Its 260 days take at least
86 hours 40 minutes, longer than the entire window. Portobello is a
year-round alternative on special soil. Cool also permits Fly Agaric.
Nori and Wakame grow in all climates then, with no watering. They need
50 and 20 growth days respectively for the first new segment. A winter
orchard offers oranges and both cocoas in every climate. Hot adds Hass,
Eureka, Picual and both palms. New players cannot count on mature trees.
A future short-cycle winter vegetable would fill a different role.

A loaded, healthy orchard with 20 available sites has a 30% chance
per eligible hour. Ten actual attempts with prompt picking give three
fruit on average and a 2.8% chance of none. A two-day visit schedule
with just two attempts has a 49% chance of none. Loading a tree does
not replay missed rolls. These are conditional probabilities, not a
prediction of how many attempts a login will trigger.

## Work and reward

Continuous, dry, one planting each. Rates use elapsed hours to the last
pick, including seasonal waits and pauses after harvesting. Item counts
are expected values. Water is drinks consumed through the crop cycle.

| Crop | First pick (hours) | Picks | Items | Drinks | Items/hour | Items/drink |
| --- | ---: | ---: | ---: | ---: | ---: | ---: |
| Portobello | 6 | 3 | 9 | 16 | 0.770 | 0.562 |
| Green Squash | 18.3 | 8 | 12 | 21 | 0.434 | 0.571 |
| Red Potato | 23.3 | 1 | 8 | 24 | 0.343 | 0.333 |
| Russet Potato | 40 | 1 | 8 | 40 | 0.200 | 0.200 |
| Jasmine Rice | 38.3 | 1 | 1 | 58 | 0.026 | 0.017 |
| Piri Pepper | 55 | 8 | 52 | 56 | 0.706 | 0.929 |

- For a first garden, Radish, Purple Carrot, Leek, Parsnip, Hard Wheat
  and Portobello reached harvest with one daily pass in every scenario
  tested across calendars and climates. With a second pass, Red Potato
  and squash are attractive choices.
- Red and Russet are worth comparing within the same recipe group.
  Their expected yield is identical. Russet takes 50 extra growth days
  and 16 extra drinks. Check uses and seasons before changing either.
- Jasmine Rice and Piri have similar water costs over a planting, yet
  the item counts differ enormously. Check what one item buys or cooks.
  Leave the economics open until those uses are known.

## Method and limitations

The offline model read the compiled variety catalog. It used the real
CropProgress, GrowthClock, PlantWater and mock persistent tags from
FarmingTestData. It reproduced CropTick's order for growth, drinking
and timer updates under suitable conditions. The water store was a
one-drink tag equivalent to wet or dry farmland. No Paper world, player
events, network delays, rain, other chunk loaders, obstructions, locks,
missed visits, consumable costs or travel time were simulated.

Of 83 varieties, 48 were simulated (43 farmland, three mushrooms,
two pitayas). Excluded from the simulation were 20 trees, two seaweeds,
nine special nonseasonal varieties and four farmland exceptions
(Candy Grape, Sunset Tea, Turbo Coffee and False Pickle). Their special
supplies or provisional balance would skew the comparisons.

Use a 30-day calendar from Early Spring through Late Winter, with the
digits giving successive window lengths. Baseline is Temperate with
232323232323. Sensitivity runs used 323232323232, 333222222333 and
222333333222. These are examples, not probabilities. Repeat the same
calendar across years. Start each crop on the first day of its local
growth interval, even if it wraps the year. Use Early Spring for a
year-round crop. Give it water immediately and check once per minute,
or every ten seconds during catch-up. Start each daily visit at the
same time. Exclude the exact logout instant. Refill empty reserves
after catch-up according to the routine. Harvest immediately, without
replanting. The continuous case assumes someone always tending the crop.
Real players starting later have less time, and rain can reduce labor.

CSV pick counts cover one growth interval or 30 days for year-round
plants. First-pick times for attentive one- and three-hour visits
continue into later intervals for perennials up to ten cycles or the
plant's lifetime. Blanks mean no result within that horizon or no
separate production phase. A refill counts a successful one-plot
watering, including an unused reserve if present. A drink counts only
water spent. A golden watering can covers multiple plots in one action.

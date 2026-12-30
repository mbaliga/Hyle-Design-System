# Meaning colours

Colour never carries meaning alone. Each role in `color.json` also has a shape and a
word, kept in `scripts/meaning-roles.json`:

| Role | Colour | Shape | Word |
|---|---|---|---|
| selected | violet | underline | Selected |
| on this device | radium | solid disc | On-device |
| from elsewhere | alien | ring | Cloud |
| error | carnelian | "!" in a disc | Error |
| needs you | carnelian | broken ring | Needs you |
| valid, on | olivine | tick | Done |

Error and needs-you share one colour on purpose. The amber they used to be split by sat
3.5 from carnelian under red-green vision, where 10 is the floor, so it told nobody
anything. The shape does that work.

On a light ground radium and alien sit inside a dark mark. Radium on white is 1.3:1.

Two scripts hold this, neither needs an install:

- `node scripts/check-meaning-colours.js`: every role has its own shape and word, and the
  signal colour is used for nothing else.
- `node scripts/check-colour.mjs`: words reach 4.5:1 and edges 3:1 in both themes, and every
  pair of colours stays 10 or more apart (OKLab x100) in normal, protan and deutan vision.

Add new roles to `meaning-roles.json`, not here.

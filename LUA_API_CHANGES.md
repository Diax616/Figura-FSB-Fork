# Lua API changes (FSB Fork)

This file lists everything this fork adds to Figura's Lua API on top of official Figura 0.1.5.
If it's not in here, it works the same as upstream.

> Heads up: these APIs only exist in **Figura (FSB Fork)**. On official Figura they're just `nil`,
> so check for them before you call them if your avatar has to work everywhere (see
> [Writing avatars that work everywhere](#writing-avatars-that-work-everywhere)).

---

## Dynamic player dimensions

Your avatar can now change your **actual hitbox and eye height**, not just how things look.
That means collisions, how big a gap you fit through, where people can hit you, and where
your camera sits all change for real, and the server knows about it.

This is different from `renderer:setEyeOffset()` and `renderer:setOffsetCameraPivot()`. Those
only run on your own game: the server and other players never see them. Dimensions are
**decided by the server** and sent to everyone.

### What you need

- The server runs the FSB Fork jar (dedicated server, Forge or Fabric).
- You run the same jar, with **"Connect to Figura Server Cloud"** checked for that server
  (*Multiplayer → Edit Server*). You'll see a *"Server Cloud connected!"* toast when you join.

It doesn't work in singleplayer, on LAN worlds, or on a Spigot/Paper server running the FSB
plugin (the plugin can't touch player hitboxes, so it answers `UNSUPPORTED`).

### Quick start

```lua
function events.entity_init()
  host:setDimensions(1.2, 1.1) -- 20% wider, 10% taller; eye height follows the height
end
```

That's it. The server checks the request, applies it, and tells everyone.

### API reference

#### `host:setDimensions(width, height, eye?)`

Asks the server to scale your hitbox and eye height.

| Argument | Type | What it does |
|---|---|---|
| `width` | number | Multiplier for the vanilla hitbox width |
| `height` | number | Multiplier for the vanilla hitbox height |
| `eye` | number, optional | Multiplier for the vanilla eye height. Defaults to `height` |

All three are **multipliers**, not sizes in blocks: `1` is vanilla, `0.5` is half, `2.0` is
double. They apply to every pose (standing, crouching, swimming, gliding), so crouching
and swimming keep working the way you'd expect. Sleeping is left alone.

**Returns** `true` if the request was sent (or it's the same as the last one, so nothing had
to be sent), `false` if you're not connected to the Server Cloud or this isn't the host.

**Errors** if any value is NaN or infinite.

`true` only means "sent". Whether the server actually applied it shows up later in `DIMENSIONS_CHANGED`.

#### `host:resetDimensions()`

Goes back to the vanilla hitbox and eye height. Same as `host:setDimensions(1, 1, 1)`.

**Returns** `true` if sent, `false` if you're not connected to the Server Cloud or this isn't the host.

#### `host:getDimensions()`

**Returns** a `Vector3` with the `width`, `height` and `eye` multipliers the **server has
confirmed** for this player (`x` = width, `y` = height, `z` = eye). It's `vec(1, 1, 1)` when
nothing's been changed.

It returns what's in effect right now, not what you last asked for: right after
`setDimensions` it still shows the old values until the server answers.

Unlike `setDimensions`, this one works on every copy of the avatar, not just the host's.
Other players' games know the confirmed values too, so a script running on someone else's
game can read them (say, to tweak the model).

#### `events.DIMENSIONS_CHANGED(applied, dimensions, reason)`

Runs **on the host only**, whenever the server answers about your dimensions.

| Argument | Type | What it is |
|---|---|---|
| `applied` | boolean | `true` if the change is in effect, `false` if the server said no |
| `dimensions` | Vector3 | The multipliers in effect now (same as `host:getDimensions()`) |
| `reason` | string or nil | Why it wasn't applied. `nil` when `applied` is `true` |

Possible `reason` values:

| Reason | What happened |
|---|---|
| `NO_SPACE` | The bigger hitbox doesn't fit where you're standing (you'd end up inside blocks or entities) |
| `INVALID` | The values weren't valid numbers |
| `UNSUPPORTED` | The server can't change hitboxes (for example the Spigot plugin) |

It also runs with `applied = true` when the server resets you on its own, for example when
your avatar gets deleted or an admin changes it with `/fsb avatar set` or `/fsb avatar clear`.

### The rules

The server enforces these. They're hardcoded, so there's no config file or permission to
change them.

- **Range:** every multiplier is clamped to **0.5 to 2.0**. Asking for `3` gets you `2`.
- **Rounding:** values are rounded to **0.01**, so `1.234` becomes `1.23`.
- **Eyes stay inside:** the eye multiplier can't be higher than the height multiplier. If you
  ask for `height = 1.1, eye = 1.4`, you get `eye = 1.1`. This keeps your eyes from poking
  out of the top of your hitbox.
- **Cooldown:** the server applies **one change every 10 ticks** (half a second). If you send
  more in that time, only the newest one counts; the rest are dropped.
- **Room to grow:** getting wider or taller needs free space around you. If it doesn't fit,
  you get `NO_SPACE`. Shrinking always works. Spectators skip this check.
- **Nothing is saved:** your dimensions go back to normal when you leave the server, when the
  server deletes or changes your avatar, and when your avatar gets unloaded or reloaded. Your
  script has to set them again (it's easiest to just set them every tick, see below).

### Examples

#### Set it once on load

Good enough if your size never changes.

```lua
function events.entity_init()
  host:setDimensions(0.9, 0.85)
end
```

If you're stuck somewhere tight when the avatar loads, though, this gets `NO_SPACE` and never
tries again. The next example handles that.

#### Set it every tick (recommended)

Calling it every tick is fine and is the easiest way to stay in sync. Repeating the same
values doesn't send anything. And after a rejection, the next call goes out again, so if you
were stuck in a tunnel, you grow as soon as there's room.

```lua
function events.tick()
  host:setDimensions(1.2, 1.1)
end
```

#### Change size based on something

Say your avatar grows over time, or based on some state. Work out the value, then send it.
Rounding to 0.01 and the cooldown are handled for you.

```lua
local MIN_SIZE = 1.0
local MAX_SIZE = 1.4

local function sizeFor(progress) -- progress goes from 0 to 1
  return MIN_SIZE + (MAX_SIZE - MIN_SIZE) * progress
end

function events.tick()
  local progress = getMyProgressSomehow() -- your own logic
  local size = sizeFor(progress)
  host:setDimensions(size, 1.0, 1.0) -- wider only; height and eyes stay vanilla
end
```

Tip: if your value changes a tiny bit every tick, round it yourself to a few steps (say every
0.05). That way you don't keep resending something new every tick.

```lua
local function snap(value, step)
  return math.floor(value / step + 0.5) * step
end

host:setDimensions(snap(size, 0.05), 1.0)
```

#### Shorter, with the camera lower

Since `eye` defaults to `height`, shrinking the height also lowers your camera:

```lua
host:setDimensions(1.0, 0.7)       -- 70% tall, eyes at 70% too
host:setDimensions(1.0, 0.7, 0.6)  -- 70% tall, eyes a bit lower than that
```

#### React to what the server says

```lua
function events.DIMENSIONS_CHANGED(applied, dims, reason)
  if applied then
    print(("Now %.2f wide, %.2f tall, eyes at %.2f"):format(dims.x, dims.y, dims.z))
  elseif reason == "NO_SPACE" then
    print("No room to grow here, find some open space")
  else
    print("Couldn't change size: " .. tostring(reason))
  end
end
```

#### Toggle with a keybind

```lua
local big = false
local key = keybinds:newKeybind("Toggle size", "key.keyboard.g")

key.press = function()
  big = not big
  if big then
    host:setDimensions(1.4, 1.3)
  else
    host:resetDimensions()
  end
end
```

Keybinds only run on the host, which is exactly where `setDimensions` works. You don't need
pings here: the server already tells everyone your new size.

#### Read the size on anyone's copy of the avatar

```lua
function events.render()
  local dims = host:getDimensions()
  models.model.root:setScale(dims.x, dims.y, dims.x) -- make the model match the hitbox
end
```

This runs on every player's game, and each one gets the confirmed values from the server.

### Writing avatars that work everywhere

On official Figura, or with an older fork jar, `host.setDimensions` doesn't exist. Check
first so your script doesn't error out:

```lua
local hasDimensions = host.setDimensions ~= nil

function events.tick()
  if hasDimensions then
    host:setDimensions(1.2, 1.1)
  end
end
```

And keep in mind that `setDimensions` returns `false` when you're not connected to the Server
Cloud (for example on a server without FSB), so you can fall back to something client-only:

```lua
function events.tick()
  if not (hasDimensions and host:setDimensions(1.0, 0.7)) then
    renderer:setOffsetCameraPivot(0, -0.5, 0) -- at least move the camera on your own screen
  end
end
```

### Stuff to keep in mind

- **Only the host can ask.** On other players' games `setDimensions` and `resetDimensions`
  just return `false`.
- **Players without FSB** (not connected to the Server Cloud, or on official Figura) see your
  normal hitbox. That only changes where *they* aim: the server still uses your real one.
- **Other size mods** (like Pehkui) also change player hitboxes. Using both at once might make
  them fight each other.
- **Reloading your avatar resets your size** for a moment, until the new script sets it again.
  If your script sets it every tick, you'll barely notice.

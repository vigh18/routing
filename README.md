# Land Routing Service

A Spring Boot service that calculates a land route between two countries using
their shared-border data. Given an origin and destination it returns the list of
border crossings needed to travel overland from one to the other.

## How it works

- On startup the application loads the country dataset from
  [mledoze/countries](https://raw.githubusercontent.com/mledoze/countries/master/countries.json)
  and builds an in-memory adjacency graph (`cca3` → bordering `cca3` codes).
  A copy of the dataset is bundled on the classpath and used automatically as a
  fallback if the remote URL is unreachable.
- A route is found with **breadth-first search** over the border graph. BFS runs
  in `O(V + E)` and returns the route with the fewest border crossings. With only
  ~250 countries this is effectively instant.
- Countries are identified by their `cca3` code (e.g. `CZE`, `ITA`).

## Requirements

- Java 17+
- Maven 3.6+

## Build

```bash
mvn clean package
```

This compiles the code, runs the tests, and produces an executable jar in
`target/land-routing-1.0.0.jar`.

## Run

Either via the Spring Boot Maven plugin:

```bash
mvn spring-boot:run
```

or from the packaged jar:

```bash
java -jar target/land-routing-1.0.0.jar
```

The service listens on port `8080`.

## API

### `GET /routing/{origin}/{destination}`

Returns the ordered list of country codes (including origin and destination) that
form a land route.

**Success — `200 OK`**

```bash
curl http://localhost:8080/routing/CZE/ITA
```

```json
{ "route": ["CZE", "AUT", "ITA"] }
```

**No land route / unknown country — `400 Bad Request`**

```bash
curl -i http://localhost:8080/routing/CZE/AUS
```

```json
{ "error": "No land route exists between CZE and AUS" }
```

A `400` is returned when:
- there is no overland crossing between the two countries (e.g. an island), or
- an origin/destination code is not a valid `cca3` country code.

## Configuration

Defaults can be overridden via standard Spring properties, e.g. to point at a
local data file:

```bash
java -jar target/land-routing-1.0.0.jar \
  --countries.data.url=file:/path/to/countries.json
```

## Tests

```bash
mvn test
```

## Scaling notes: bidirectional BFS

The implementation uses a single, plain BFS from the origin. For the ~250-country
dataset this is the right choice — the graph is tiny, so even the worst case
(visiting every node) is microseconds, and the code stays trivial to read.

It's worth noting *why* a few "obvious" optimisations don't actually help here,
and which one would if the graph were much larger:

- **Searching from the destination instead of the origin gives nothing.** Borders
  are symmetric (if A borders B, then B borders A), so the graph is *undirected*.
  BFS origin→destination and destination→origin explore the same number of nodes
  and have identical `O(V + E)` cost; only the order of the resulting path differs.

- **Bidirectional BFS is the real optimisation.** Instead of searching from one
  end, run two BFS frontiers simultaneously — one from the origin, one from the
  destination — and stop as soon as they meet in the middle. This roughly turns
  the number of explored nodes from `b^d` into `2 · b^(d/2)` (where `b` is the
  average branching factor and `d` the path length), which is a large saving for
  long paths in big graphs.

  ```
  plain BFS:          ~ b^d
  bidirectional BFS:  ~ 2 · b^(d/2)
  ```

For this task bidirectional BFS would add real complexity (two frontiers, two
predecessor maps, meeting-point detection, and stitching/​reversing the two halves
into one path) for no measurable gain, so it was deliberately left out. On a graph
with millions of nodes — e.g. a road network — bidirectional BFS or A* (with a
geographic distance heuristic) would be the natural next step.

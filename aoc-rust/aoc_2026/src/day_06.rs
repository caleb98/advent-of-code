use std::collections::{HashMap, HashSet, VecDeque};

#[derive(Debug, Default)]
pub struct WireData {
    connections: HashMap<i64, HashSet<i64>>,
    corners: HashSet<i64>,
}

trait Coord<T> {
    fn x(&self) -> T;
    fn y(&self) -> T;
}

impl<T: Copy> Coord<T> for (T, T) {
    fn x(&self) -> T {
        self.0
    }

    fn y(&self) -> T {
        self.1
    }
}

fn build_grid(data: &WireData, start: i64, orientation: bool) -> HashMap<i64, (i32, i32)> {
    let mut grid = HashMap::new();
    grid.insert(start, (0, 0));

    let first_cons: Vec<_> = data
        .connections
        .get(&start)
        .unwrap()
        .iter()
        .copied()
        .collect();

    let [first, second] = &first_cons[..] else {
        panic!("Provided start point was not a corner.");
    };

    let &horizontal = if orientation { first } else { second };
    let &vertical = if orientation { second } else { first };

    grid.insert(horizontal, (1, 0));
    grid.insert(vertical, (0, 1));

    let h_cons = data.connections.get(&horizontal).unwrap().iter();
    let v_cons = data.connections.get(&vertical).unwrap().iter();
    let mut queue: VecDeque<_> = h_cons
        .chain(v_cons)
        .filter(|n| !grid.contains_key(n))
        .copied()
        .collect();

    while let Some(visit) = queue.pop_front() {
        if grid.contains_key(&visit) {
            continue;
        }

        let adjacent: Vec<_> = data
            .connections
            .get(&visit)
            .unwrap()
            .iter()
            .filter_map(|c| grid.get(c))
            .collect();

        let pos = match adjacent[..] {
            [&(x, 0)] => (x + 1, 0),
            [&(0, y)] => (0, y + 1),
            [&(x1, y1), &(x2, y2)] => (x1.max(x2), y1.max(y2)),
            _ => panic!("Unexpected adjacency points: {:?}", adjacent),
        };

        grid.insert(visit, pos);

        for node in data.connections.get(&visit).unwrap() {
            queue.push_back(*node);
        }
    }

    grid
}

fn csv_grid(grid: &HashMap<i64, (i32, i32)>) -> String {
    let lookup: HashMap<_, _> = grid.iter().map(|(k, (x, y))| ((*x, *y), *k)).collect();
    let mut csv = String::new();

    for row in 0.. {
        for col in 0.. {
            match lookup.get(&(col, row)) {
                Some(node) => {
                    if col != 0 {
                        csv += ",";
                    }

                    csv += node.to_string().as_ref();
                }
                None => break,
            }
        }

        csv += "\n";

        if !lookup.contains_key(&(0, row)) {
            break;
        }
    }

    csv
}

pub fn part_one(input: &str, data: &mut WireData) {
    for line in input.trim().lines() {
        let (from, tos) = line.split_once("-").unwrap();
        let from = from.parse::<i64>().unwrap();
        let tos: HashSet<_> = tos.split(",").map(|s| s.parse::<i64>().unwrap()).collect();

        for to in &tos {
            data.connections.entry(*to).or_default().insert(from);
        }

        data.connections.entry(from).or_default().extend(&tos);
    }

    for (node, cons) in data.connections.iter() {
        if cons.len() == 2 {
            data.corners.insert(*node);
        }
    }

    let mut costs = HashMap::new();
    for &node in data.corners.iter() {
        costs.insert(node, 0i64);
    }

    let mut queue: VecDeque<_> = data.corners.iter().copied().collect();
    while let Some(node) = &queue.pop_front() {
        let cost = costs.get(node).unwrap();
        let next = cost + 1;

        for &adjacent in data.connections.get(node).unwrap() {
            let adj_cost = *costs.get(&adjacent).unwrap_or(&i64::MAX);
            if next < adj_cost {
                costs.insert(adjacent, next);
                queue.push_back(adjacent);
            }
        }
    }

    let mut costs: Vec<_> = costs.iter().collect();
    costs.sort_by_key(|(_, cost)| *cost);

    let (node, cost) = costs.last().unwrap();
    println!("Middle: {node} ({cost})");
}

pub fn part_two(_input: &str, data: &mut WireData) {
    for test_corner in data.corners.iter() {
        for orientation in [true, false] {
            println!("Testing: {orientation:-5} {test_corner:6}");
            let grid = build_grid(data, *test_corner, orientation);

            let &a = grid.get(&1).unwrap();
            let &b = grid.get(&2).unwrap();
            let &c = grid.get(&3).unwrap();

            println!("{:?}", (a, b, c));

            println!("\nCSV:\n{}\n", csv_grid(&grid));

            if matches!((a, b, c), ((47, 30), (29, 59), (56, 35))) {
                let (x, y) = grid.get(&2026).unwrap();
                println!("Node 2026 is at ({x}, {y})");
                return;
            }

            println!();
        }
    }
}

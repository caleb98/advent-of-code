use std::collections::{HashMap, HashSet, VecDeque};

use aoc_lib::coord::Coord;
use itertools::Itertools;

#[derive(Debug, Default)]
pub struct WireData {
    connections: HashMap<i64, HashSet<i64>>,
    corners: HashSet<i64>,
}

struct Grid {
    fixed: HashMap<(i64, i64), i64>,
    nodes: HashMap<i64, (i64, i64)>,
}

impl Grid {
    fn new(fixed: HashMap<(i64, i64), i64>) -> Self {
        Self {
            fixed,
            nodes: HashMap::default(),
        }
    }

    fn extend(mut self, node: i64, pos: (i64, i64)) -> Option<Self> {
        if self.nodes.contains_key(&node) {
            return None;
        }

        if self.fixed.get(&pos).is_some_and(|&fixed| fixed != node) {
            return None;
        }

        self.nodes.insert(node, pos);
        Some(self)
    }

    fn get_pos(&self, node: i64) -> Option<(i64, i64)> {
        self.nodes.get(&node).copied()
    }

    fn contains(&self, node: i64) -> bool {
        self.nodes.contains_key(&node)
    }
}

fn find_matching_grid(fixed: Vec<(i64, (i64, i64))>, data: &WireData) -> Grid {
    let (start_node, start_pos) = fixed[0];
    let cons = data.connections.get(&start_node).unwrap();
    let fixed: HashMap<_, _> = fixed.iter().map(|&(n, p)| (p, n)).collect();

    for arrangement in cons.iter().permutations(4) {
        let [&n, &e, &s, &w] = arrangement[..] else {
            panic!("Invalid arrangement: {arrangement:?}");
        };

        let grid = Some(Grid::new(fixed.clone()))
            .and_then(|g| g.extend(n, start_pos.north()))
            .and_then(|g| g.extend(s, start_pos.south()))
            .and_then(|g| g.extend(e, start_pos.east()))
            .and_then(|g| g.extend(w, start_pos.west()));

        let Some(mut grid) = grid else {
            continue;
        };

        let mut queue: VecDeque<_> = data
            .connections
            .get(&n)
            .unwrap()
            .iter()
            .chain(data.connections.get(&e).unwrap().iter())
            .chain(data.connections.get(&s).unwrap().iter())
            .chain(data.connections.get(&w).unwrap().iter())
            .collect();

        while let Some(visit) = queue.pop_front() {}
    }

    panic!("Couldn't find a matching gid.");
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

pub fn part_two(_input: &str, data: &mut WireData) {}

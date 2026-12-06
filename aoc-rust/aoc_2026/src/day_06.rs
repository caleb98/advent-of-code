use std::collections::{HashMap, HashSet, VecDeque};

#[derive(Debug, Default)]
pub struct WireData {
    connections: HashMap<i64, HashSet<i64>>,
    corners: HashSet<i64>,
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

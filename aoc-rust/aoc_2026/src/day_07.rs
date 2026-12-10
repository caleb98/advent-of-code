use std::collections::HashMap;

use aoc_lib::coord::Coord;

#[derive(Debug, Default)]
pub struct PositionData {
    node_pos: HashMap<String, Coord>,
    pos_node: HashMap<Coord, String>,
}

impl PositionData {
    fn get_pos(&self, node: &str) -> Option<Coord> {
        self.node_pos.get(node).copied()
    }

    fn get_node(&self, pos: Coord) -> Option<&String> {
        self.pos_node.get(&pos)
    }
}

#[derive(Debug)]
enum Location {
    At(Coord),
    Relative(String, Coord),
    Between(String, String),
}

fn get_giant_x_len(node: &str, data: &PositionData) -> i64 {
    let Some(pos) = data.get_pos(node) else {
        return 0;
    };

    for dist in 1.. {
        let tl = pos.translate(-dist, -dist);
        let tr = pos.translate(dist, -dist);
        let bl = pos.translate(-dist, dist);
        let br = pos.translate(dist, dist);

        if data.get_node(tl).is_none()
            || data.get_node(tr).is_none()
            || data.get_node(bl).is_none()
            || data.get_node(br).is_none()
        {
            return dist - 1;
        }
    }

    panic!("The X never ended.");
}

impl TryFrom<&str> for Location {
    type Error = String;

    fn try_from(value: &str) -> Result<Self, Self::Error> {
        if value.starts_with("at") {
            let rem = value.replace("at ", "");
            let (x, y) = rem.split_once(",").unwrap();
            let coord = (x.parse().unwrap(), y.parse().unwrap()).into();
            Ok(Self::At(coord))
        } else if value.starts_with("between") {
            let rem = value.replace("between ", "");
            let parts = rem.split(" ").collect::<Vec<_>>();
            let [a, _, b] = parts[..] else {
                return Err(format!("Couldn't extract parts from between: {value}"));
            };
            Ok(Self::Between(a.to_string(), b.to_string()))
        } else if value.starts_with("+") || value.starts_with("-") {
            let (coords, from) = value.split_once(" from ").unwrap();
            let (x, y) = coords.split_once(",").unwrap();
            Ok(Self::Relative(
                from.to_string(),
                (x.parse().unwrap(), y.parse().unwrap()).into(),
            ))
        } else {
            Err(format!("Invalid location: {value}"))
        }
    }
}

pub fn part_one(input: &str, positions: &mut HashMap<String, Coord>) {
    let mut locations = HashMap::new();
    let mut unknown = Vec::new();
    for line in input.trim().lines() {
        let (node, rest) = line.split_once(" ").unwrap();
        match Location::try_from(rest.replace("is ", "").as_ref()) {
            Ok(loc) => {
                locations.insert(node.to_string(), loc);
                unknown.push(node);
            }
            Err(msg) => println!("{msg}"),
        }
    }

    loop {
        let remaining = unknown.len();
        unknown.retain(|&node| match &locations.get(node).unwrap() {
            Location::At(coord) => {
                positions.insert(node.to_string(), *coord);
                println!("{node} -> {:?}", coord);
                false
            }
            Location::Relative(from, delta) => {
                let Some(&from_coords) = positions.get(from) else {
                    return true;
                };

                positions.insert(node.to_string(), from_coords + *delta);
                println!("{node} -> {:?}", from_coords + *delta);
                false
            }
            Location::Between(a, b) => {
                let Some(&a) = positions.get(a) else {
                    return true;
                };

                let Some(&b) = positions.get(b) else {
                    return true;
                };

                let delta = (b - a) / 2;
                positions.insert(node.to_string(), a + delta);
                println!("{node} -> {:?}", a + delta);
                false
            }
        });

        if remaining == unknown.len() {
            break;
        }
    }

    println!();
    if let Some(coord) = positions.get("SHOVEL") {
        println!("SHOVEL at {},{}", coord.x, coord.y);
    } else {
        println!("SHOVEL not found! 🥲");
    }
}

pub fn part_two(_: &str, positions: &mut HashMap<String, Coord>) {
    let node_pos = positions.clone();
    let pos_node = positions.iter().map(|(k, &v)| (v, k.clone())).collect();
    let data = PositionData { node_pos, pos_node };

    let mut keys = positions.keys();
    let first = keys.next().unwrap();
    let mut max_x_value = get_giant_x_len(first, &data);
    let mut max_x_node = first;

    for node in keys {
        let x = get_giant_x_len(node, &data);
        if x > max_x_value {
            max_x_value = x;
            max_x_node = node;
        }
    }

    println!(
        "Max X: {max_x_node} ({:?}) with size {max_x_value}",
        positions.get(max_x_node).unwrap()
    );

    if let Some(coord) = positions.get("X") {
        println!("X at {},{}", coord.x, coord.y);
    }
}

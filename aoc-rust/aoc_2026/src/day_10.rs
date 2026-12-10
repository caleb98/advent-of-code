use aoc_lib::{coord::Coord, grid::Grid, input, pathfind};

pub fn part_one(input: &str) {
    let sections = input::sections(input);
    let regions: Vec<_> = sections
        .iter()
        .map(|s| Grid::from_input_default(s, '#'))
        .collect();

    let mut region_costs = Vec::new();

    for region in regions {
        let mut region_cost = 0;
        let robots = region.get_coords_with_value('@');
        let shelters = region.get_coords_with_value('S');

        for robot_pos in robots {
            let costs = pathfind::compute_costs_exhaustive(
                |n| {
                    n.get_nesw()
                        .iter()
                        .filter(|c| region.get(c) != '#')
                        .copied()
                        .collect()
                },
                |_, _| 1,
                *robot_pos,
                0,
            );

            let mut found_shelter = false;
            for shelter in &shelters {
                if let Some(distance) = costs.get(shelter) {
                    found_shelter = true;
                    region_cost += distance;
                    break;
                }
            }

            if !found_shelter {
                panic!("Couldn't locate shelter for robot {robot_pos}");
            }
        }

        region_costs.push(region_cost);
    }

    let answer: i64 = region_costs.iter().product();
    println!("{answer}");
}

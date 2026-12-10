use aoc_lib::{
    coord::Coord,
    grid::{Grid, WithDefault},
};

#[derive(Debug)]
enum Connect {
    Yes,
    No,
    Unk,
}

fn get_connect(c: char, valid: &[char]) -> Connect {
    match c {
        '#' => Connect::No,
        '.' => Connect::Unk,
        _ if valid.contains(&c) => Connect::Yes,
        _ => Connect::No,
    }
}

fn resolve_damaged(neighbors: [char; 4]) -> Option<char> {
    let connections = [
        get_connect(neighbors[0], &['F', '7', '|']),
        get_connect(neighbors[1], &['J', '7', '-']),
        get_connect(neighbors[2], &['J', 'L', '|']),
        get_connect(neighbors[3], &['F', 'L', '-']),
    ];

    // println!(
    //     "{} -> {connections:?}",
    //     neighbors.iter().collect::<String>()
    // );

    use Connect::{No, Unk, Yes};

    match connections {
        [No, No, _, _] => Some('7'),
        [_, No, No, _] => Some('J'),
        [_, _, No, No] => Some('L'),
        [No, _, _, No] => Some('F'),

        [_, Yes, _, Yes] => Some('-'),
        [Yes, _, Yes, _] => Some('|'),

        [Yes, Yes, _, _] => Some('L'),
        [_, Yes, Yes, _] => Some('F'),
        [_, _, Yes, Yes] => Some('7'),
        [Yes, _, _, Yes] => Some('J'),

        [_, No, _, No] => Some('|'),
        [No, _, No, _] => Some('-'),

        _ => None,
    }
}

fn base_cost(c: char) -> i64 {
    match c {
        '|' => 2,
        '-' => 3,
        'F' => 5,
        '7' => 7,
        'L' => 11,
        'J' => 13,
        _ => 0,
    }
}

fn get_print_cost(grid: &Grid<char, WithDefault<char>>) -> i64 {
    let mut sum = 0;
    for x in grid.x_range() {
        for y in grid.y_range() {
            let coord = Coord::new(x, y);
            let base = base_cost(grid.get(&coord));
            let factor = 1 + y + (x * 1000);
            sum += base * factor;
        }
    }
    sum
}

pub fn part_one(input: &str) {
    let mut grid = Grid::from_input_default(input, '#');
    // println!("{:?}", resolve_damaged(['F', '|', '.', '#']));
    loop {
        let mut changed = false;

        for x in grid.x_range() {
            for y in grid.y_range() {
                let coord = Coord::new(x, y);

                if grid.get(&coord) != '.' {
                    continue;
                }

                if let Some(replacement) = resolve_damaged(grid.get_nesw(&coord)) {
                    grid.insert(coord, replacement);
                    changed = true;
                }
            }
        }

        if !changed {
            break;
        }

        println!("{grid}");
    }

    println!("\n{grid}");
    println!("Cost: {}", get_print_cost(&grid));
}

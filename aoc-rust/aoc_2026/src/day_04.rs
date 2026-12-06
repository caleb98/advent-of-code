trait SubOpt<T> {
    fn sub(&self, start: usize, len: usize) -> Vec<Option<T>>;
}

impl<T> SubOpt<T> for [T]
where
    T: Clone,
{
    fn sub(&self, start: usize, len: usize) -> Vec<Option<T>> {
        (start..start + len).map(|i| self.get(i).cloned()).collect()
    }
}

fn print_parts(parts: &[Option<char>]) {
    println!(
        "\t\t{}",
        parts.iter().map(|p| p.unwrap_or('?')).collect::<String>()
    )
}

fn find_instructions(target: &str) -> String {
    const TRACE: bool = false;

    if TRACE {
        println!("target: '{target}'");
    }

    let chars: Vec<_> = target.chars().collect();
    for test_len in 1..chars.len() {
        let mut parts = chars.sub(0, test_len);
        let mut valid = true;

        if TRACE {
            println!(
                "\ttest_len = {test_len} ({})",
                parts.iter().map(|p| p.unwrap_or('?')).collect::<String>()
            );
        }

        for start in (0..chars.len()).step_by(test_len).skip(1) {
            let test = chars.sub(start, test_len);
            debug_assert!(test.len() == parts.len());

            if TRACE {
                print_parts(&parts);
            }

            for (existing, required) in parts.iter_mut().zip(&test) {
                match (&existing, required) {
                    (Some('?'), Some(a)) | (None, Some(a)) => {
                        *existing = Some(*a);
                    }
                    (_, Some('?')) => {}
                    (Some(a), Some(b)) if a != b => {
                        if TRACE {
                            println!("\t\t{a} != {b}");
                        }
                        valid = false;
                        break;
                    }
                    _ => {}
                }
            }

            if !valid {
                break;
            }
        }

        if valid {
            return parts.iter().map(|p| p.unwrap_or('?')).collect();
        }
    }

    if TRACE {
        println!();
    }

    target.to_string()
}

pub fn part_one(input: &str) {
    let mut total = 0;
    for code in input.trim().lines() {
        let instructions = find_instructions(code);
        println!("{:-20} -> {}", code, instructions);
        total += instructions.len();
    }

    println!("\nTotal: {total}")
}

pub fn part_two(input: &str) {
    let combined = input.trim().lines().collect::<String>();
    let instructions = find_instructions(&combined);
    println!("Solution: {instructions}");
    println!("Cost:     {}", instructions.len());
}

use std::fmt::Write;

pub fn sections(input: &str) -> Vec<String> {
    let mut sections = Vec::new();
    let mut current = String::new();

    for line in input.trim().lines() {
        if line.is_empty() {
            sections.push(current);
            current = String::new();
        } else {
            writeln!(current, "{line}").expect("should be able to write to a string");
        }
    }

    if !current.is_empty() {
        sections.push(current);
    }

    sections
}

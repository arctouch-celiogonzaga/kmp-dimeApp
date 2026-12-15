"""Tests for scripts/convert-strings.py. Run: python3 -m unittest discover -s scripts/tests"""
import importlib.util
import os
import re
import unittest

SCRIPT = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "convert-strings.py")
spec = importlib.util.spec_from_file_location("convert_strings", SCRIPT)
convert = importlib.util.module_from_spec(spec)
spec.loader.exec_module(convert)


class PlaceholderTest(unittest.TestCase):
    def test_single_object_becomes_s(self):
        self.assertEqual("Delete '%s'?", convert.convert_placeholders("Delete '%@'?"))

    def test_several_arguments_become_positional(self):
        self.assertEqual("%1$s a day for %2$d days", convert.convert_placeholders("%@ a day for %lld days"))

    def test_existing_positions_are_kept(self):
        self.assertEqual("%2$s then %1$s", convert.convert_placeholders("%2$@ then %1$@"))

    def test_lone_percent_is_doubled_in_a_formatted_string(self):
        self.assertEqual("%d%% off", convert.convert_placeholders("%lld% off"))

    def test_escaped_percent_stays_escaped(self):
        self.assertEqual("%s is 100%% done", convert.convert_placeholders("%@ is 100%% done"))

    def test_plain_text_is_unchanged(self):
        self.assertEqual("50% off", convert.convert_placeholders("50% off"))


class EscapingTest(unittest.TestCase):
    def test_quotes_newlines_and_xml_are_escaped(self):
        self.assertEqual("It\\'s \\\"a\\\"\\n&amp; &lt;b&gt;", convert.android_text('It\'s "a"\n& <b>'))

    def test_leading_at_and_question_mark_are_escaped(self):
        self.assertEqual("\\@home", convert.android_text("@home"))
        self.assertEqual("\\?", convert.android_text("?"))


class ParserTest(unittest.TestCase):
    def test_comments_are_skipped_but_urls_in_values_survive(self):
        text = '/* header */\n// section\n"link" = "https://dime.app"; // trailing\n"q" = "say \\"hi\\"";'
        self.assertEqual({"link": "https://dime.app", "q": 'say "hi"'}, convert.parse_strings(text))


class NamingTest(unittest.TestCase):
    def test_names_are_valid_resource_identifiers(self):
        for key in ["Get Started", "%@ budget %@", "2 weeks", "%@", "Ä", "x" * 80]:
            self.assertRegex(convert.resource_name(key), r"^[a-z][a-z0-9_]*$", key)

    def test_java_keywords_get_a_prefix(self):
        self.assertEqual("s_continue", convert.resource_name("Continue"))
        self.assertEqual("s_new", convert.resource_name("New"))

    def test_colliding_keys_get_a_suffix_in_sorted_order(self):
        self.assertEqual({"Spent": "spent", "spent": "spent_2"}, convert.assign_names(["spent", "Spent"]))

    def test_locale_folders(self):
        self.assertEqual("values", convert.android_folder("en"))
        self.assertEqual("values-pt-rBR", convert.android_folder("pt-BR"))
        self.assertEqual("values-b+zh+Hans", convert.android_folder("zh-Hans"))
        self.assertEqual("values-in", convert.android_folder("id"))


class GeneratedResourcesTest(unittest.TestCase):
    """Runs against app/Localizations, the real source."""

    @classmethod
    def setUpClass(cls):
        cls.files = convert.build()
        cls.names = {
            path: set(re.findall(r'<(?:string|plurals) name="([^"]+)"', content)) for path, content in cls.files.items()
        }
        cls.default = next(p for p in cls.files if p.endswith(os.path.join("values", "strings.xml")))

    def test_all_28_locales_generate(self):
        self.assertEqual(28, len(self.files))

    def test_every_locale_key_exists_in_english_so_missing_keys_fall_back(self):
        for path, names in self.names.items():
            self.assertLessEqual(names, self.names[self.default], path)

    def test_a_key_missing_in_english_uses_the_key_text(self):
        locales = convert.load_locales()
        english = locales["en"][0]
        missing = sorted(set().union(*(s.keys() for s, _ in locales.values())) - english.keys())
        self.assertTrue(missing, "expected the source to have keys missing in English")
        name = convert.assign_names(set().union(*(s.keys() for s, _ in locales.values())))[missing[0]]
        self.assertIn(f'<string name="{name}">{convert.android_text(missing[0])}</string>', self.files[self.default])

    def test_plural_quantities_are_preserved(self):
        russian = next(c for p, c in self.files.items() if "values-ru" in p)
        block = re.search(r'<plurals name="d_days_left">(.*?)</plurals>', russian, re.S).group(1)
        self.assertEqual(["zero", "one", "few", "many", "other"], re.findall(r'quantity="(\w+)"', block))
        self.assertIn('<item quantity="few">осталось %d дня</item>', block)

    def test_plural_zero_is_also_a_string_for_count_zero(self):
        german = next(c for p, c in self.files.items() if "values-de" in p)
        self.assertIn('<string name="d_days_left_zero">Leer</string>', german)


if __name__ == "__main__":
    unittest.main()

#!/usr/bin/env python3
from __future__ import annotations

import json
from pathlib import Path


OUTPUT_DIR = Path("worksheet-data/english/dossier-sans-titre-3")

SET_LABELS = ["第一套", "第二套", "第三套", "第四套", "第五套", "第六套", "第七套", "第八套"]


def mcq(question: str, options: list[str], answer: str, sentence: str) -> dict:
    return {
        "number": 0,
        "question": question,
        "options": options,
        "answer_index": options.index(answer),
        "answer_text": answer,
        "answer_sentence": sentence,
    }


def either(question: str, choices: list[str], answer: str, sentence: str) -> dict:
    return {
        "number": 0,
        "question": question,
        "choices": choices,
        "answer_index": choices.index(answer),
        "answer_text": answer,
        "answer_sentence": sentence,
    }


SETS = [
    [
        {
            "title": "There be 句型的陈述句",
            "mcq": [
                mcq("There ______ a cat under the chair.", ["are", "is", "am", "be"], "is", "There is a cat under the chair."),
                mcq("There ______ two books on the desk.", ["is", "am", "are", "be"], "are", "There are two books on the desk."),
                mcq("There ______ some milk in the bottle.", ["are", "is", "be", "am"], "is", "There is some milk in the bottle."),
                mcq("There ______ a pen and three pencils in the box.", ["is", "are", "am", "be"], "is", "There is a pen and three pencils in the box."),
                mcq("There ______ five apples and some juice on the table.", ["is", "are", "am", "be"], "are", "There are five apples and some juice on the table."),
            ],
            "either_or": [
                either("There (is / are) a rabbit in the garden.", ["is", "are"], "is", "There is a rabbit in the garden."),
                either("There (is / are) many flowers near the house.", ["is", "are"], "are", "There are many flowers near the house."),
                either("There (is / are) some soup in the bowl.", ["is", "are"], "is", "There is some soup in the bowl."),
                either("There (is / are) a fridge and two cupboards in the kitchen.", ["is", "are"], "is", "There is a fridge and two cupboards in the kitchen."),
                either("There (is / are) six eggs and some bread in the bag.", ["is", "are"], "are", "There are six eggs and some bread in the bag."),
            ],
        },
        {
            "title": "There be 句型的一般疑问句及回答",
            "mcq": [
                mcq("______ there any water in the glass?", ["Are", "Is", "Do", "Does"], "Is", "Is there any water in the glass?"),
                mcq("______ there any students in the classroom?", ["Is", "Are", "Do", "Does"], "Are", "Are there any students in the classroom?"),
                mcq("Is there a playground in your school? Yes, ______ is.", ["it", "there", "that", "this"], "there", "Is there a playground in your school? Yes, there is."),
                mcq("Are there any oranges on the tree? No, there ______.", ["isn't", "aren't", "don't", "doesn't"], "aren't", "Are there any oranges on the tree? No, there aren't."),
                mcq("How many ducks ______ there on the lake?", ["is", "are", "am", "be"], "are", "How many ducks are there on the lake?"),
            ],
            "either_or": [
                either("(Is / Are) there a library in your school?", ["Is", "Are"], "Is", "Is there a library in your school?"),
                either("(Is / Are) there any chairs in the room?", ["Is", "Are"], "Are", "Are there any chairs in the room?"),
                either("(Is / Are) there any milk in the fridge?", ["Is", "Are"], "Is", "Is there any milk in the fridge?"),
                either("Are there any toys on the floor? Yes, there (are / is).", ["are", "is"], "are", "Are there any toys on the floor? Yes, there are."),
                either("Is there a map on the wall? No, there (isn't / aren't).", ["isn't", "aren't"], "isn't", "Is there a map on the wall? No, there isn't."),
            ],
        },
    ],
    [
        {
            "title": "some 和 any 的用法",
            "mcq": [
                mcq("I have ______ stickers in my bag.", ["any", "some", "much", "a"], "some", "I have some stickers in my bag."),
                mcq("Do you have ______ crayons?", ["some", "any", "a", "an"], "any", "Do you have any crayons?"),
                mcq("There isn't ______ rice in the bowl.", ["some", "any", "many", "a"], "any", "There isn't any rice in the bowl."),
                mcq("Would you like ______ juice?", ["any", "some", "many", "an"], "some", "Would you like some juice?"),
                mcq("There are ______ eggs, but there isn't ______ milk.", ["some; any", "any; some", "some; some", "any; any"], "some; any", "There are some eggs, but there isn't any milk."),
            ],
            "either_or": [
                either("I don't have (some / any) pens.", ["some", "any"], "any", "I don't have any pens."),
                either("Can I have (some / any) water?", ["some", "any"], "some", "Can I have some water?"),
                either("There are (some / any) fish in the river.", ["some", "any"], "some", "There are some fish in the river."),
                either("Are there (some / any) mangoes in the box?", ["some", "any"], "any", "Are there any mangoes in the box?"),
                either("She needs (some / any) paper for her card.", ["some", "any"], "some", "She needs some paper for her card."),
            ],
        },
        {
            "title": "现在分词的构成",
            "mcq": [
                mcq("What is the -ing form of \"play\"?", ["plaing", "playing", "played", "plays"], "playing", "The -ing form of play is playing."),
                mcq("What is the -ing form of \"make\"?", ["makeing", "making", "makes", "makking"], "making", "The -ing form of make is making."),
                mcq("What is the -ing form of \"run\"?", ["runing", "running", "runs", "runned"], "running", "The -ing form of run is running."),
                mcq("What is the -ing form of \"swim\"?", ["swiming", "swimming", "swims", "swimmed"], "swimming", "The -ing form of swim is swimming."),
                mcq("What is the -ing form of \"watch\"?", ["watching", "watchhing", "watched", "watches"], "watching", "The -ing form of watch is watching."),
            ],
            "either_or": [
                either("The -ing form of take is (taking / takeing).", ["taking", "takeing"], "taking", "The -ing form of take is taking."),
                either("The -ing form of cook is (cooking / cookking).", ["cooking", "cookking"], "cooking", "The -ing form of cook is cooking."),
                either("The -ing form of have is (having / haveing).", ["having", "haveing"], "having", "The -ing form of have is having."),
                either("The -ing form of cut is (cutting / cuting).", ["cutting", "cuting"], "cutting", "The -ing form of cut is cutting."),
                either("The -ing form of wash is (washing / washhing).", ["washing", "washhing"], "washing", "The -ing form of wash is washing."),
            ],
        },
    ],
    [
        {
            "title": "现在进行时的句型",
            "mcq": [
                mcq("She ______ washing the clothes now.", ["is", "are", "am", "be"], "is", "She is washing the clothes now."),
                mcq("They ______ cleaning the room at the moment.", ["is", "are", "am", "do"], "are", "They are cleaning the room at the moment."),
                mcq("______ your mother cooking soup in the kitchen?", ["Are", "Is", "Does", "Do"], "Is", "Is your mother cooking soup in the kitchen?"),
                mcq("What ______ the boys doing beside the lake?", ["is", "are", "do", "does"], "are", "What are the boys doing beside the lake?"),
                mcq("Are the twins buying snacks? Yes, ______.", ["they are", "they do", "they aren't", "we are"], "they are", "Are the twins buying snacks? Yes, they are."),
            ],
            "either_or": [
                either("My father (is / are) reading a newspaper now.", ["is", "are"], "is", "My father is reading a newspaper now."),
                either("The children are (play / playing) in the playground.", ["play", "playing"], "playing", "The children are playing in the playground."),
                either("(Is / Are) Mike making a cake now?", ["Is", "Are"], "Is", "Is Mike making a cake now?"),
                either("No, she (isn't / aren't) cooking dinner.", ["isn't", "aren't"], "isn't", "No, she isn't cooking dinner."),
                either("What are you (do / doing) now?", ["do", "doing"], "doing", "What are you doing now?"),
            ],
        },
        {
            "title": "情态动词 can 的用法",
            "mcq": [
                mcq("The traffic light is red. We ______ cross the road now.", ["can", "can't", "do", "don't"], "can't", "The traffic light is red. We can't cross the road now."),
                mcq("Birds ______ fly in the sky.", ["can't", "can", "are", "do"], "can", "Birds can fly in the sky."),
                mcq("Can Helen draw pictures? Yes, ______.", ["she can", "he can", "she does", "he does"], "she can", "Can Helen draw pictures? Yes, she can."),
                mcq("Can he ______?", ["runs", "running", "skate", "skates"], "skate", "Can he skate?"),
                mcq("It's rainy. We ______ play football outside.", ["can", "can't", "are", "don't"], "can't", "It's rainy. We can't play football outside."),
            ],
            "either_or": [
                either("Ducks (can / can't) swim.", ["can", "can't"], "can", "Ducks can swim."),
                either("You (can / can't) run in the cinema.", ["can", "can't"], "can't", "You can't run in the cinema."),
                either("Can you (play / playing) the piano?", ["play", "playing"], "play", "Can you play the piano?"),
                either("He can't (dance / dancing).", ["dance", "dancing"], "dance", "He can't dance."),
                either("She can skate, but I (can / can't).", ["can", "can't"], "can't", "She can skate, but I can't."),
            ],
        },
    ],
    [
        {
            "title": "Thank you for... 的用法",
            "mcq": [
                mcq("Thank you for ______ me.", ["help", "helping", "helps", "helped"], "helping", "Thank you for helping me."),
                mcq("Thank you for your ______.", ["help", "helping", "helps", "helped"], "help", "Thank you for your help."),
                mcq("Thank you for ______ with me.", ["play", "plays", "playing", "played"], "playing", "Thank you for playing with me."),
                mcq("Thank you for ______ care of us.", ["take", "takes", "taking", "took"], "taking", "Thank you for taking care of us."),
                mcq("Thank you for ______ my bike.", ["fix", "fixing", "fixes", "fixed"], "fixing", "Thank you for fixing my bike."),
            ],
            "either_or": [
                either("Thank you for (helping / help) me carry the box.", ["helping", "help"], "helping", "Thank you for helping me carry the box."),
                either("Thank you for your (help / helping).", ["help", "helping"], "help", "Thank you for your help."),
                either("Thank you for (making / make) a cake for us.", ["making", "make"], "making", "Thank you for making a cake for us."),
                either("Thanks for (come / coming) today.", ["come", "coming"], "coming", "Thanks for coming today."),
                either("Thank you for (reading / read) my card.", ["reading", "read"], "reading", "Thank you for reading my card."),
            ],
        },
        {
            "title": "share 的用法",
            "mcq": [
                mcq("Let's share the books ______ our friends.", ["to", "with", "in", "for"], "with", "Let's share the books with our friends."),
                mcq("Would you mind sharing a table ______ me?", ["in", "to", "with", "of"], "with", "Would you mind sharing a table with me?"),
                mcq("She shares her cake ______ her brother.", ["with", "to", "at", "in"], "with", "She shares her cake with her brother."),
                mcq("We can share the apples ______ them.", ["for", "of", "with", "to"], "with", "We can share the apples with them."),
                mcq("Don't forget to share your toys ______ others.", ["with", "to", "in", "at"], "with", "Don't forget to share your toys with others."),
            ],
            "either_or": [
                either("Share your pencils (with / to) me.", ["with", "to"], "with", "Share your pencils with me."),
                either("They share dinner (with / in) their grandparents.", ["with", "in"], "with", "They share dinner with their grandparents."),
                either("Would you mind sharing the sofa (with / to) us?", ["with", "to"], "with", "Would you mind sharing the sofa with us?"),
                either("Let's share this room (with / for) Jane.", ["with", "for"], "with", "Let's share this room with Jane."),
                either("He shares his story (with / of) the class.", ["with", "of"], "with", "He shares his story with the class."),
            ],
        },
    ],
    [
        {
            "title": "序数词 first, second, third 的用法",
            "mcq": [
                mcq("She is the ______ student in the line.", ["two", "second", "three", "five"], "second", "She is the second student in the line."),
                mcq("There are ______ birds in the tree.", ["five", "fifth", "second", "first"], "five", "There are five birds in the tree."),
                mcq("Thursday is the ______ day of the week.", ["five", "fifth", "second", "three"], "fifth", "Thursday is the fifth day of the week."),
                mcq("I live on the ______ floor.", ["three", "third", "two", "one"], "third", "I live on the third floor."),
                mcq("Today is my sister's ______ birthday.", ["three", "fifth", "third", "two"], "third", "Today is my sister's third birthday."),
            ],
            "either_or": [
                either("There are (three / third) rooms on this floor.", ["three", "third"], "three", "There are three rooms on this floor."),
                either("Mr Brown is my (one / first) teacher.", ["one", "first"], "first", "Mr Brown is my first teacher."),
                either("The (two / second) one is my classmate.", ["two", "second"], "second", "The second one is my classmate."),
                either("Monday is the (second / two) day of the week.", ["second", "two"], "second", "Monday is the second day of the week."),
                either("The library is on the (third / three) floor.", ["third", "three"], "third", "The library is on the third floor."),
            ],
        },
        {
            "title": "help 的用法",
            "mcq": [
                mcq("Let's ______ the old man carry the heavy bag.", ["help", "helps", "helping", "to help"], "help", "Let's help the old man carry the heavy bag."),
                mcq("A helpful student always ______ his classmates.", ["help", "helps", "helping", "helped"], "helps", "A helpful student always helps his classmates."),
                mcq("My mother helps me ______ my homework.", ["to", "with", "for", "of"], "with", "My mother helps me with my homework."),
                mcq("Can you ______ me?", ["help", "helps", "helping", "helped"], "help", "Can you help me?"),
                mcq("I help my mum ______ dinner.", ["cook", "cooks", "cooking", "cooked"], "cook", "I help my mum cook dinner."),
            ],
            "either_or": [
                either("Can you (help / helps) me?", ["help", "helps"], "help", "Can you help me?"),
                either("She (help / helps) her grandma every day.", ["help", "helps"], "helps", "She helps her grandma every day."),
                either("Let's help him (carry / carries) the bag.", ["carry", "carries"], "carry", "Let's help him carry the bag."),
                either("My dad helps me (with / to) English.", ["with", "to"], "with", "My dad helps me with English."),
                either("We want to (help / helps) the little girl.", ["help", "helps"], "help", "We want to help the little girl."),
            ],
        },
    ],
    [
        {
            "title": "let 的用法",
            "mcq": [
                mcq("Let's ______ a fruit salad at home.", ["make", "makes", "making", "to make"], "make", "Let's make a fruit salad at home."),
                mcq("Let ______ have a look.", ["I", "me", "my", "mine"], "me", "Let me have a look."),
                mcq("Let ______ dance with us.", ["she", "her", "hers", "he"], "her", "Let her dance with us."),
                mcq("Let ______ go home. It's late.", ["him", "he", "his", "they"], "him", "Let him go home. It's late."),
                mcq("Let us ______ the room.", ["clean", "cleans", "cleaning", "to clean"], "clean", "Let us clean the room."),
            ],
            "either_or": [
                either("Let's (have / to have) a music lesson.", ["have", "to have"], "have", "Let's have a music lesson."),
                either("Let (me / I) help you.", ["me", "I"], "me", "Let me help you."),
                either("Let (they / them) go to the library.", ["they", "them"], "them", "Let them go to the library."),
                either("Let her (dance / dancing).", ["dance", "dancing"], "dance", "Let her dance."),
                either("Let's (help / helping) the little girl.", ["help", "helping"], "help", "Let's help the little girl."),
            ],
        },
        {
            "title": "It's time to... 和 It's time for... 的用法",
            "mcq": [
                mcq("It's time ______ play basketball.", ["for", "to", "with", "of"], "to", "It's time to play basketball."),
                mcq("It's time ______ lunch.", ["to", "for", "with", "of"], "for", "It's time for lunch."),
                mcq("It's time ______ English class.", ["to", "for", "at", "of"], "for", "It's time for English class."),
                mcq("It's time ______ swim. Come on!", ["for", "to", "with", "in"], "to", "It's time to swim. Come on!"),
                mcq("Is it time ______ go home?", ["for", "to", "with", "of"], "to", "Is it time to go home?"),
            ],
            "either_or": [
                either("It's time (to / for) breakfast.", ["to", "for"], "for", "It's time for breakfast."),
                either("It's time (to / for) get up.", ["to", "for"], "to", "It's time to get up."),
                either("It's time (to / for) school.", ["to", "for"], "for", "It's time for school."),
                either("It's time (to / for) have dinner.", ["to", "for"], "to", "It's time to have dinner."),
                either("Is it time (to / for) bed?", ["to", "for"], "for", "Is it time for bed?"),
            ],
        },
    ],
    [
        {
            "title": "名词所有格 's 的用法",
            "mcq": [
                mcq("This is ______ classroom. The students love it.", ["the students", "student", "the student's", "the students'"], "the students'", "This is the students' classroom. The students love it."),
                mcq("Whose bag is this? It's ______.", ["my sister", "my sister's", "my sisters", "my sisters'"], "my sister's", "Whose bag is this? It's my sister's."),
                mcq("The ______ office is next to our classroom.", ["teachers'", "teacher", "teachers", "teacher's"], "teachers'", "The teachers' office is next to our classroom."),
                mcq("Look at ______ new bike. It's Tom and Jim's.", ["they", "theirs", "their", "them"], "their", "Look at their new bike. It's Tom and Jim's."),
                mcq("These are ______ books. They are not my books.", ["the children", "child", "the child's", "the children's"], "the children's", "These are the children's books. They are not my books."),
            ],
            "either_or": [
                either("This is (Tom's / Tom) ruler.", ["Tom's", "Tom"], "Tom's", "This is Tom's ruler."),
                either("The (teachers' / teacher) office is big.", ["teachers'", "teacher"], "teachers'", "The teachers' office is big."),
                either("It's my (sister's / sisters) bag.", ["sister's", "sisters"], "sister's", "It's my sister's bag."),
                either("These are the (students' / student) desks.", ["students'", "student"], "students'", "These are the students' desks."),
                either("The (children's / childrens') books are new.", ["children's", "childrens'"], "children's", "The children's books are new."),
            ],
        },
        {
            "title": "感叹句的用法",
            "mcq": [
                mcq("______ a big house!", ["What", "How", "What a", "How a"], "What", "What a big house!"),
                mcq("______ beautiful flowers they are!", ["How", "What", "What a", "How a"], "What", "What beautiful flowers they are!"),
                mcq("______ tidy the room is!", ["What", "How", "What a", "How a"], "How", "How tidy the room is!"),
                mcq("______ busy weekend we have!", ["What", "How", "What a", "How a"], "What a", "What a busy weekend we have!"),
                mcq("______ nice the day is!", ["What", "How", "What a", "How a"], "How", "How nice the day is!"),
            ],
            "either_or": [
                either("(What / How) a nice cake!", ["What", "How"], "What", "What a nice cake!"),
                either("(What / How) beautiful the flowers are!", ["What", "How"], "How", "How beautiful the flowers are!"),
                either("(What / How) lovely cats they are!", ["What", "How"], "What", "What lovely cats they are!"),
                either("(What a / How a) busy day!", ["What a", "How a"], "What a", "What a busy day!"),
                either("(What / How) hot it is today!", ["What", "How"], "How", "How hot it is today!"),
            ],
        },
    ],
    [
        {
            "title": "介词 for 的用法",
            "mcq": [
                mcq("I cook soup ______ my family.", ["to", "for", "with", "at"], "for", "I cook soup for my family."),
                mcq("Can you get some apples ______ us?", ["to", "of", "for", "with"], "for", "Can you get some apples for us?"),
                mcq("She makes a card ______ her mother.", ["for", "to", "at", "in"], "for", "She makes a card for her mother."),
                mcq("They are making a big dinner ______ Dad.", ["to", "with", "for", "at"], "for", "They are making a big dinner for Dad."),
                mcq("This gift is ______ you.", ["for", "to", "of", "with"], "for", "This gift is for you."),
            ],
            "either_or": [
                either("I buy a book (for / to) my sister.", ["for", "to"], "for", "I buy a book for my sister."),
                either("Please get some water (for / with) Grandma.", ["for", "with"], "for", "Please get some water for Grandma."),
                either("She makes a card (for / to) Dad.", ["for", "to"], "for", "She makes a card for Dad."),
                either("This cake is (for / to) you.", ["for", "to"], "for", "This cake is for you."),
                either("Mum cooks fish soup (for / at) him.", ["for", "at"], "for", "Mum cooks fish soup for him."),
            ],
        },
        {
            "title": "how 引导的特殊疑问句",
            "mcq": [
                mcq("How ______ the soup? It's yummy.", ["are", "is", "do", "does"], "is", "How is the soup? It's yummy."),
                mcq("How ______ your parents feel today? They feel excited.", ["do", "does", "is", "are"], "do", "How do your parents feel today? They feel excited."),
                mcq("How ______ Lucy help in the kitchen? She cuts the potatoes.", ["do", "is", "does", "are"], "does", "How does Lucy help in the kitchen? She cuts the potatoes."),
                mcq("How ______ you feel after dinner? I feel full.", ["do", "does", "is", "are"], "do", "How do you feel after dinner? I feel full."),
                mcq("How's the fish? ______ delicious.", ["It's", "They're", "He's", "She's"], "It's", "How's the fish? It's delicious."),
            ],
            "either_or": [
                either("How (is / are) the tomato soup?", ["is", "are"], "is", "How is the tomato soup?"),
                either("How (do / does) your father feel?", ["do", "does"], "does", "How does your father feel?"),
                either("How (do / does) the children help?", ["do", "does"], "do", "How do the children help?"),
                either("How (is / are) the flowers?", ["is", "are"], "are", "How are the flowers?"),
                either("How (do / does) you feel?", ["do", "does"], "do", "How do you feel?"),
            ],
        },
    ],
]


def worksheet(set_index: int, points: list[dict]) -> dict:
    set_label = SET_LABELS[set_index]
    for point_index, point in enumerate(points, start=1):
        point["point_number"] = point_index
        for item_index, item in enumerate(point["mcq"], start=1 + (point_index - 1) * 5):
            item["number"] = item_index
        for item_index, item in enumerate(point["either_or"], start=11 + (point_index - 1) * 5):
            item["number"] = item_index

    return {
        "schema_version": "1.0",
        "title": f"英语基础语法测试卷（四下期末复习·{set_label}）",
        "set_label": set_label,
        "rendering": {
            "fontsize": "11pt",
            "geometry": "margin=1.65cm",
            "linestretch": 1.28,
            "option_layout": "two_per_line",
        },
        "generation_rules": {
            "mcq_option_order": "fixed_within_knowledge_point",
            "notes": "Based on the available pages 1-5 and 9-10 from source-materials/english/dossier-sans-titre-3.",
        },
        "knowledge_points": points,
    }


def main() -> int:
    OUTPUT_DIR.mkdir(parents=True, exist_ok=True)
    for index, points in enumerate(SETS):
        data = worksheet(index, points)
        path = OUTPUT_DIR / f"{data['title']}.json"
        path.write_text(json.dumps(data, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
        print(path)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())

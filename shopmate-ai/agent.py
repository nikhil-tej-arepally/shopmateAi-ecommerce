
import time
import logging

from dotenv import load_dotenv
load_dotenv()

from langchain.agents import create_agent
from langchain_groq import ChatGroq
from langgraph.checkpoint.memory import InMemorySaver

from prompts import SYSTEM_PROMPT

from tools.product_tools import (
    search_products,
    get_product_details,
    compare_products
)


logging.basicConfig(level=logging.INFO)
logger = logging.getLogger("shopmate-ai")


model = ChatGroq(
    model="openai/gpt-oss-120b",
    temperature=0
)


memory = InMemorySaver()


agent = create_agent(
    model=model,
    tools=[
        search_products,
        get_product_details,
        compare_products
    ],
    system_prompt=SYSTEM_PROMPT,
    checkpointer=memory
)


def chat(message: str, session_id: str):

    start_time = time.perf_counter()

    logger.info("Received message: %s", message)

    try:
        response = agent.invoke(
            {
                "messages": [
                    {
                        "role": "user",
                        "content": message
                    }
                ]
            },
            config={
                "configurable": {
                    "thread_id": session_id
                }
            }
        )

        answer = response["messages"][-1].content

        elapsed = time.perf_counter() - start_time

        logger.info(
            "AI response completed in %.2f seconds",
            elapsed
        )

        return answer

    except Exception:
        logger.exception("AI agent failed")
        raise

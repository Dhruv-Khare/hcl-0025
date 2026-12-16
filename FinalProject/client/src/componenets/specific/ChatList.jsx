import { Box, Stack, Typography } from "@mui/material";
import ChatItem from "../shared/ChatItem";

const ChatList = ({
  w = "100%",
  chats = [],
  chatId,
  onlineUsers = [],
  newMessagesAlert = [
    {
      chatId: "",
      count: 0,
    },
  ],
  handleDeleteChat,
}) => {
  return (
    <Stack
      width={w}
      direction={"column"}
      overflow={"auto"}
      height={"100%"}
      sx={{ p: 1, gap: 0.5 }}
    >
      <Box sx={{ px: 1.25, py: 1.5 }}>
        <Typography variant="overline" color="text.secondary" fontWeight={800}>
          Messages
        </Typography>
        <Typography variant="h6" fontWeight={800}>
          Chats
        </Typography>
      </Box>
      {chats?.map((data, index) => {
        const { avatar, id, _id, name, groupChat, members } = data;
        const chatItemId = id ?? _id;
        const isOnline = members?.some((member) =>
          onlineUsers.some((onlineId) => String(onlineId) === String(member)),
        );
        const newMessageAlert = newMessagesAlert.find(
          ({ chatId: alertChatId }) => String(alertChatId) === String(chatItemId),
        );
        return (
          <ChatItem
            index={index}
            newMessageAlert={newMessageAlert}
            isOnline={isOnline}
            avatar={avatar}
            name={name}
            _id={chatItemId}
            key={chatItemId}
            groupChat={groupChat}
            sameSender={String(chatId) === String(chatItemId)}
            handleDeleteChat={handleDeleteChat}
          />
        );
      })}
    </Stack>
  );
};

export default ChatList;

import { createSlice } from "@reduxjs/toolkit";
import { getorSaveLocalstorage } from "../../lib/features";
import { NEW_MESSAGE_ALERT } from "../../contants/event";

const initialState = {
  notificationCount: 0,
  newMessageAlert: getorSaveLocalstorage({ key: NEW_MESSAGE_ALERT, get: true }) || [
    {
      chatId: "",
      count: 0,
    },
  ],
};

const chatSlice = createSlice({
  name: "chat",
  initialState,
  reducers: {
    incrementNotification: (state) => {
      state.notificationCount = state.notificationCount + 1;
    },
    resetNotificationCount: (state) => {
      state.notificationCount = 0;
    },
    setNewMessageAlert: (state, action) => {
      const incomingId = String(action.payload.chatId);
      const index = state.newMessageAlert.findIndex(
        (item) => String(item.chatId) === incomingId,
      );

      if (index !== -1) {
        state.newMessageAlert[index].count += 1;
      } else {
        state.newMessageAlert.push({
          chatId: incomingId,
          count: 1,
        });
      }
    },
    removeNewMessageAlert: (state, action) => {
      const targetId = String(action.payload);
      state.newMessageAlert = state.newMessageAlert.filter(
        (item) => String(item.chatId) !== targetId,
      );
    },
  },
});

export default chatSlice;
export const {
  incrementNotification,
  resetNotificationCount,
  setNewMessageAlert,
  removeNewMessageAlert,
} = chatSlice.actions;

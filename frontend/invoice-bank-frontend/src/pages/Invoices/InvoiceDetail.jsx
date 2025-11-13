import { useState } from 'react'
import { useParams } from 'react-router-dom'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import {
  Box,
  Paper,
  Typography,
  Button,
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableRow,
  TextField,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
} from '@mui/material'
import { api } from '../../api/axios'

export default function InvoiceDetail() {
  const { id } = useParams()
  const queryClient = useQueryClient()
  const [cancelDialog, setCancelDialog] = useState(false)
  const [cancelReason, setCancelReason] = useState('')

  const { data: invoice, isLoading } = useQuery({
    queryKey: ['invoice', id],
    queryFn: async () => {
      const response = await api.get(`/invoices/${id}`)
      return response.data.data
    },
  })

  const approveMutation = useMutation({
    mutationFn: () => api.post(`/invoices/${id}/approve`),
    onSuccess: () => queryClient.invalidateQueries(['invoice', id]),
  })

  const sendMutation = useMutation({
    mutationFn: () => api.post(`/invoices/${id}/send`),
    onSuccess: () => queryClient.invalidateQueries(['invoice', id]),
  })

  const cancelMutation = useMutation({
    mutationFn: (reason) => api.post(`/invoices/${id}/cancel`, null, { params: { reason } }),
    onSuccess: () => {
      queryClient.invalidateQueries(['invoice', id])
      setCancelDialog(false)
      setCancelReason('')
    },
  })

  if (isLoading) return <div>Loading...</div>
  if (!invoice) return <div>Invoice not found</div>

  return (
    <div>
      <Box display="flex" justifyContent="space-between" mb={2}>
        <Typography variant="h4">Invoice {invoice.invoiceNumber}</Typography>
        <Box>
          {invoice.status === 'DRAFT' && (
            <Button variant="contained" onClick={() => approveMutation.mutate()} sx={{ mr: 1 }}>
              Approve
            </Button>
          )}
          {invoice.status === 'APPROVED' && (
            <Button variant="contained" onClick={() => sendMutation.mutate()} sx={{ mr: 1 }}>
              Send
            </Button>
          )}
          {invoice.status !== 'CANCELLED' && invoice.status !== 'PAID' && (
            <Button variant="outlined" color="error" onClick={() => setCancelDialog(true)}>
              Cancel
            </Button>
          )}
        </Box>
      </Box>

      <Paper sx={{ p: 3, mb: 2 }}>
        <Typography variant="h6" gutterBottom>Invoice Details</Typography>
        <Box display="grid" gridTemplateColumns="repeat(2, 1fr)" gap={2}>
          <div>
            <Typography variant="body2" color="text.secondary">Customer</Typography>
            <Typography variant="body1">{invoice.customerName}</Typography>
          </div>
          <div>
            <Typography variant="body2" color="text.secondary">Status</Typography>
            <Typography variant="body1">{invoice.status}</Typography>
          </div>
          <div>
            <Typography variant="body2" color="text.secondary">Issue Date</Typography>
            <Typography variant="body1">{invoice.issueDate}</Typography>
          </div>
          <div>
            <Typography variant="body2" color="text.secondary">Due Date</Typography>
            <Typography variant="body1">{invoice.dueDate}</Typography>
          </div>
          <div>
            <Typography variant="body2" color="text.secondary">Total Amount</Typography>
            <Typography variant="body1">${invoice.totalAmount}</Typography>
          </div>
          <div>
            <Typography variant="body2" color="text.secondary">Paid Amount</Typography>
            <Typography variant="body1">${invoice.paidAmount}</Typography>
          </div>
        </Box>
      </Paper>

      <Paper sx={{ p: 3 }}>
        <Typography variant="h6" gutterBottom>Invoice Lines</Typography>
        <Table>
          <TableHead>
            <TableRow>
              <TableCell>Description</TableCell>
              <TableCell>Quantity</TableCell>
              <TableCell>Unit Price</TableCell>
              <TableCell>Tax Rate</TableCell>
              <TableCell>Total</TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {invoice.lines?.map((line, idx) => (
              <TableRow key={idx}>
                <TableCell>{line.description}</TableCell>
                <TableCell>{line.quantity}</TableCell>
                <TableCell>${line.unitPrice}</TableCell>
                <TableCell>{line.taxRate}%</TableCell>
                <TableCell>${line.totalLineAmount}</TableCell>
              </TableRow>
            ))}
          </TableBody>
        </Table>
      </Paper>

      <Dialog open={cancelDialog} onClose={() => setCancelDialog(false)}>
        <DialogTitle>Cancel Invoice</DialogTitle>
        <DialogContent>
          <TextField
            fullWidth
            multiline
            rows={4}
            label="Cancellation Reason"
            value={cancelReason}
            onChange={(e) => setCancelReason(e.target.value)}
            sx={{ mt: 2 }}
          />
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setCancelDialog(false)}>Cancel</Button>
          <Button variant="contained" color="error" onClick={() => cancelMutation.mutate(cancelReason)}>
            Confirm Cancel
          </Button>
        </DialogActions>
      </Dialog>
    </div>
  )
}

